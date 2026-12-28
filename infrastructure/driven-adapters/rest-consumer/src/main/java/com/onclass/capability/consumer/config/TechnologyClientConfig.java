package com.onclass.capability.consumer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.resource.web.reactive.function.client.ServerBearerExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class TechnologyClientConfig {

    @Bean
    public WebClient technologyWebClient(WebClient.Builder builder, TechnologyClientProperties properties) {
        return builder
                .baseUrl(properties.url())
                .filter(new ServerBearerExchangeFilterFunction())
                .build();
    }
}
