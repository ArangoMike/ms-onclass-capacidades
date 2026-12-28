package com.onclass.capability.api;

import com.onclass.capability.api.dto.CapabilityResponse;
import com.onclass.capability.api.dto.RegisterCapabilityRequest;
import com.onclass.capability.usecase.registercapability.RegisterCapabilityUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CapabilityHandler {

    private final RegisterCapabilityUseCase registerCapabilityUseCase;

    public Mono<ServerResponse> register(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterCapabilityRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Request body is required")))
                .flatMap(request -> registerCapabilityUseCase.register(request.name(), request.description(),
                        request.technologyIds()))
                .map(CapabilityResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }
}
