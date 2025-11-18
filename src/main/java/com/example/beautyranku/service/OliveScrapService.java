package com.example.beautyranku.service;

import com.example.beautyranku.dto.OriginOliveResponse;
import com.example.beautyranku.dto.OriginReviewResponseDto;
import com.example.beautyranku.infra.OliveSimple;
import com.example.beautyranku.infra.OliveSimpleRepo;
import com.example.beautyranku.infra.OriginOliveReview;
import com.example.beautyranku.infra.OriginOliveReviewRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OliveScrapService {

    private final WebClient originOliveClient;

    private final WebClient originOliveReviewClient;

    private final OliveSimpleRepo oliveSimpleRepo;
    private final OriginOliveReviewRepo originOliveReviewRepo;

//    private final JPAQueryFactory jpaQueryFactory;

//    private final List<String> CATEGORY_LIST = List.of("all",
//            "10000010001","10000010009","10000010010","10000010011","10000010002",
//            "10000010012","10000010006","10000010008","10000010007","10000010005",
//            "10000010004","10000010003","10000020001","10000020002","10000020003",
//            "10000020005","10000020004","10000030007","10000030005","10000030006"
//    );

    @Transactional
    public void originOliveScraper() {
        /* todo
        1. 오리진 랭킹 스크랩
        2. 글로벌 랭킹 스크랩
        3. 비교 후 글로벌을 메인으로 후 오리진 id 부여
        */
        List<OriginOliveResponse> result = this.fetchOriginOliveYoung().block();

        if (result == null || result.isEmpty()) {
            log.warn("empty result originOliveScraper");
            return;
        }

        List<OliveSimple> entity = new ArrayList<>();

        for (OriginOliveResponse oor : result) {
            OliveSimple o = oliveSimpleRepo.findByOriginId(oor.getOriginProductid());

            if (o != null) { continue; }
            entity.add(new OliveSimple(oor, "makeup"));

        }
        oliveSimpleRepo.saveAll(entity);
    }

    private Mono<List<OriginOliveResponse>> fetchOriginOliveYoung() {

        return originOliveClient.get()
                .uri("?fltDispCatNo=10000010002")
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseOriginOliveResponse);
    }

    private List<OriginOliveResponse> parseOriginOliveResponse(String html) {
        Document doc = Jsoup.parse(html);

        Elements infos = doc.select("ul.cate_prd_list li .prd_info");
        List<OriginOliveResponse> items = new ArrayList<>(infos.size());


        for (Element info : infos) {

            // 1) div.prd_info > a
            Element a = info.selectFirst("> a");
            if (a == null) continue;

            String href = a.absUrl("href");                 // 절대 URL
            String goodsNo = a.attr("data-ref-goodsNo");

            // 2) div.prd_info > a > img[src]
            Element img = a.selectFirst("img");
            String imageSrc = (img != null) ? img.absUrl("src") : null;

            // 3) 브랜드 텍스트
            Element brandEl = info.selectFirst("div.prd_name > a > span.tx_brand");
            String brand = brandEl != null ? brandEl.text().trim() : "";

            // 4) 제품명 텍스트
            Element nameEl = info.selectFirst("div.prd_name > a > p.tx_name");
            String name = nameEl != null ? nameEl.text().trim() : "";

            // 최소 유효성
            if (href.isEmpty() && goodsNo.isEmpty() && imageSrc == null && brand.isEmpty() && name.isEmpty()) {
                continue;
            }
            items.add(
                    OriginOliveResponse.builder()
                            .originProductid(goodsNo)
                            .originImageUrl(imageSrc)
                            .originBrandName(brand)
                            .originProductName(name)
                            .build()
            );
        }
        return items;
    }

    //==================================================================================

    @Transactional
    public void originReviewScraper() {
        List<OliveSimple> simpleList = oliveSimpleRepo.findAll();

        for (OliveSimple o : simpleList) {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }


            List<OriginReviewResponseDto> d = fetchOriginOliveReview(o.getOriginId()).block();

            if (d == null || d.isEmpty()) { continue; }

            o.updateReviewInfo(d.get(0).getReviewCnt(), d.get(0).getReviewScore());

            List<OriginOliveReview> reList = new ArrayList<>();

            for (OriginReviewResponseDto rd : d) {

                OriginOliveReview oor = OriginOliveReview.builder()
                        .title(rd.getTitle())
                        .labelA(rd.getLabel_1())
                        .valueA(rd.getValue())
                        .labelB(rd.getLabel_2())
                        .valueB(rd.getValue())
                        .labelC(rd.getLabel_3())
                        .valueC(rd.getValue3())
                        .build();

                reList.add(oor);
            }

            originOliveReviewRepo.saveAll(reList);
            o.addReview(reList);

        }
    }

    private Mono<List<OriginReviewResponseDto>> fetchOriginOliveReview(String productId) {

        return originOliveReviewClient.post()
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters
                        .fromFormData("goodsNo", productId)
                )
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseOriginOliveReviewResponse);

    }

    private List<OriginReviewResponseDto> parseOriginOliveReviewResponse(String html) {
        Document doc = Jsoup.parse(html);

        // 1) 리뷰 카운트 & 스코어 먼저 파싱
        String reviewCnt = null;
        double reviewScore = 0.0;

        Element cntEl = doc.selectFirst("div.product_rating_area p.total em");
        if (cntEl != null) {
            reviewCnt = cntEl.text();
        }

        Element scoreEl = doc.selectFirst("div.product_rating_area p.num strong");
        if (scoreEl != null) {
            try {
                reviewScore = Double.parseDouble(scoreEl.text().trim());
            } catch (NumberFormatException e) {
                reviewScore = 0.0;
            }
        }

        List<OriginReviewResponseDto> result = new ArrayList<>();

        Elements dls = doc.select("div.poll_all dl.poll_type2");

        for (Element dl : dls) {

            // 1) 항목명 (예: 발색력, 지속력)
            String title = dl.selectFirst("dt span").text();

            // 2) li 리스트
            Elements items = dl.select("dd ul.list > li");

            // li가 무조건 3개라고 가정
            String label1 = items.get(0).selectFirst("span.txt").text();
            int value1 = Integer.parseInt(items.get(0).selectFirst("em.per").attr("data-value"));

            String label2 = items.get(1).selectFirst("span.txt").text();
            int value2 = Integer.parseInt(items.get(1).selectFirst("em.per").attr("data-value"));

            String label3 = items.get(2).selectFirst("span.txt").text();
            int value3 = Integer.parseInt(items.get(2).selectFirst("em.per").attr("data-value"));

            OriginReviewResponseDto dto = OriginReviewResponseDto.builder()
                    .reviewCnt(reviewCnt)
                    .reviewScore(reviewScore)
                    .title(title)
                    .label_1(label1)
                    .value(value1)
                    .label_2(label2)
                    .value2(value2)
                    .label_3(label3)
                    .value3(value3)
                    .build();

            result.add(dto);
        }
        return result;
    }
}
