package com.onclass.capability.api;

import com.onclass.capability.api.dto.CapabilityPageResponse;
import com.onclass.capability.api.dto.CapabilityResponse;
import com.onclass.capability.api.dto.RegisterCapabilityRequest;
import com.onclass.capability.model.capability.CapabilityDetail;
import com.onclass.capability.model.page.Page;
import com.onclass.capability.usecase.listcapabilities.ListCapabilitiesUseCase;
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

    static final String PAGE_PARAM = "page";
    static final String SIZE_PARAM = "size";
    static final String SORT_BY_PARAM = "sortBy";
    static final String DIRECTION_PARAM = "direction";

    private final RegisterCapabilityUseCase registerCapabilityUseCase;
    private final ListCapabilitiesUseCase listCapabilitiesUseCase;

    public Mono<ServerResponse> register(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterCapabilityRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Request body is required")))
                .flatMap(request -> registerCapabilityUseCase.register(request.name(), request.description(),
                        request.technologyIds()))
                .map(CapabilityResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> list(ServerRequest serverRequest) {
        return Mono.defer(() -> findPage(serverRequest))
                .map(CapabilityPageResponse::from)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    private Mono<Page<CapabilityDetail>> findPage(ServerRequest serverRequest) {
        return listCapabilitiesUseCase.list(
                readInteger(serverRequest, PAGE_PARAM),
                readInteger(serverRequest, SIZE_PARAM),
                serverRequest.queryParam(SORT_BY_PARAM).orElse(null),
                serverRequest.queryParam(DIRECTION_PARAM).orElse(null));
    }

    private static Integer readInteger(ServerRequest serverRequest, String param) {
        try {
            return serverRequest.queryParam(param).map(Integer::valueOf).orElse(null);
        } catch (NumberFormatException error) {
            throw new ServerWebInputException("Query parameter '%s' must be an integer".formatted(param), null, error);
        }
    }
}
