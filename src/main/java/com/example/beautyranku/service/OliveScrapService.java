package com.example.beautyranku.service;

import com.example.beautyranku.dto.OriginOliveResponse;
import com.example.beautyranku.infra.OliveSimple;
import com.example.beautyranku.infra.OliveSimpleRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OliveScrapService {

    private final WebClient originOliveClient;
    private final OliveSimpleRepo oliveSimpleRepo;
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
}
