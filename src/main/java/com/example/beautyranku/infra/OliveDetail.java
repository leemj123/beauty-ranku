package com.example.beautyranku.infra;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.List;

@Entity
@Getter
public class OliveDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private OliveSimple oliveSimple;



    private List<S3file> oliveDetailImgUrl;



    //private List<OliveS3Global> globalScrollImgList;


}
