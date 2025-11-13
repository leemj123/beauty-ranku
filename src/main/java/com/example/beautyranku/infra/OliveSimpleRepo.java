package com.example.beautyranku.infra;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OliveSimpleRepo extends JpaRepository<OliveSimple,Long> {

    boolean existsByOriginId(String key);
    OliveSimple findByOriginId(String key);
}
