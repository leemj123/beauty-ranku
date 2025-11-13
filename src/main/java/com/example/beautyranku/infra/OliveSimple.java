package com.example.beautyranku.infra;

import com.example.beautyranku.dto.OriginOliveResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class OliveSimple {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true, nullable = false)
    private String originId;

    private String globalId;

    private String category;

    private String originBrand;

    private String originThumbnailUrl;
    private String originProductName;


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

}
