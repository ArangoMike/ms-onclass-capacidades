package com.onclass.capability.consumer;

import com.onclass.capability.consumer.config.TechnologyClientProperties;
import com.onclass.capability.consumer.dto.TechnologySummaryResponse;
import com.onclass.capability.model.technology.Technology;
import com.onclass.capability.model.technology.exception.TechnologiesUnavailableException;
import com.onclass.capability.model.technology.gateways.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TechnologyRestConsumer implements TechnologyGateway {

    private static final String TECHNOLOGIES_BY_IDS_URI = "/api/v1/technologies?ids={ids}";

    private final WebClient technologyWebClient;
    private final TechnologyClientProperties properties;

    @Override
    public Flux<Technology> findByIds(List<Long> ids) {
        return technologyWebClient.get()
                .uri(TECHNOLOGIES_BY_IDS_URI, join(ids))
                .retrieve()
                .bodyToFlux(TechnologySummaryResponse.class)
                .map(TechnologySummaryResponse::toModel)
                .collectList()
                .timeout(properties.timeout())
                .onErrorMap(TechnologiesUnavailableException::new)
                .flatMapIterable(technologies -> technologies);
    }

    private static String join(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
