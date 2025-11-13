package com.example.beautyranku.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Configuration
public class WebClientConfig {

    @Bean(name = "originOliveClient")
    public WebClient originOliveClient() {
        return WebClient.builder()
                .baseUrl("https://www.oliveyoung.co.kr/store/main/getBestList.do")
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                        .build())
                .defaultHeader(HttpHeaders.USER_AGENT,
                                "PostmanRuntime/7.50.0")
                .defaultHeader(HttpHeaders.COOKIE,
                        "OYSESSIONID=8f4899ae-e2b8-49ac-a5d9-24b75255e001; __cf_bm=d2z.kxAOCy10So1aRyJmyIRs9SBtQUP0lWQBACqFeqU-1762935298-1.0.1.1-5zv6kb1nY95t2oZQr.O4lpk4k.6JZiHyJ0dN5E8XslXoaAJYolbBjgdhvD.4a7r2hSILLeBD1d8EffAVnlmEN7PIvMuLgYZkQ51Xx21ErBo; _cfuvid=TH_jQN4t.1PSvf3Mk3jQwbRaFbR.AqJaxXsE8qlMDTo-1762914913962-0.0.1.1-604800000; OYSESSIONID=8f4899ae-e2b8-49ac-a5d9-24b75255e001; SCOUTER=x23dltt5rfg144")
                .build();

    }
}
