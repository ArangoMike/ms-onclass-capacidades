package com.onclass.capability.consumer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("adapter.technologies")
public record TechnologyClientProperties(String url, Duration timeout) {
}
