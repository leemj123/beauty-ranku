package com.example.beautyranku.controller;

import com.example.beautyranku.service.OliveScrapService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/beauty")
public class MainController {

    private final OliveScrapService oliveScrapService;

    @PostMapping("/scrap")
    public void originOliveScrap() {
       oliveScrapService.originOliveScraper();
    }

    @PostMapping("/review")
    public void reviewOriginOliveScrap() {
        oliveScrapService.originReviewScraper();
    }
}
