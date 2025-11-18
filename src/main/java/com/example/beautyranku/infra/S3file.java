package com.example.beautyranku.infra;

import jakarta.persistence.*;

@Entity
public class S3file {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    private String fileUrl;
}
