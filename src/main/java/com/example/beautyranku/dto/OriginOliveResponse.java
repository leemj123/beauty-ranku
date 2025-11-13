package com.example.beautyranku.dto;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data @ToString
@Builder
public class OriginOliveResponse {
    private String originProductid;
    private String originImageUrl;
    private String originBrandName;
    private String originProductName;

}
