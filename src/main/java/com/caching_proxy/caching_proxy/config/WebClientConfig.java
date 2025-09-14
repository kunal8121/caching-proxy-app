package com.caching_proxy.caching_proxy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient getWebClient(WebClient.Builder builder) {
        return builder.build();    // default WebClient without base URL
    }

}
