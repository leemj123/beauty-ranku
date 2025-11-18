package com.example.beautyranku.infra;

import com.example.beautyranku.dto.OriginOliveResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class OliveSimple {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String originId;

    private String category;

    private String originBrand;

    private String originThumbnailUrl;
    private String originProductName;

    private String globalId;
    private String globalName;
    private String globalBrand;

    private int globalPrice;

    @OneToOne
    private OliveDetail oliveDetail;

    private String reviewCnt;
    private double reviewScore;

    @OneToMany(mappedBy = "oliveSimple", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<OriginOliveReview> originOliveReviewList;


    public OliveSimple(OriginOliveResponse oor, String category) {
        this.category = category;
        this.originId = oor.getOriginProductid();
        this.originBrand = oor.getOriginBrandName();
        this.originThumbnailUrl = oor.getOriginImageUrl();
        this.originProductName = oor.getOriginProductName();
    }

    public void updateCategory(String category) {
        this.category = category;
    }

    public void updateReviewInfo(String reviewCnt, double reviewScore) {
        this.reviewCnt = reviewCnt;
        this.reviewScore = reviewScore;
    }

    public void addReview(List<OriginOliveReview> oorList) {
        originOliveReviewList.addAll(oorList);
        oorList.stream().forEach(i -> i.updateOriginItem(this));
    }

}
