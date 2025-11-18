package com.example.beautyranku.infra;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OriginOliveReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "olive_simple_id")
    private OliveSimple oliveSimple;

    private String title;

    private String labelA;
    private int valueA;
    private String labelB;
    private int valueB;
    private String labelC;
    private int valueC;

    public void updateOriginItem(OliveSimple os) {
        this.oliveSimple = os;
    }
}
