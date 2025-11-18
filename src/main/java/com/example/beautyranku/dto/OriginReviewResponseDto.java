package com.example.beautyranku.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OriginReviewResponseDto {

    private String productId;

    private String reviewCnt;
    private double reviewScore;

    private String title;

    private String label_1;
    private int value;

    private String label_2;
    private int value2;

    private String label_3;
    private int value3;
}
