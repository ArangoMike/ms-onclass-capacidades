package com.onclass.capability.usecase.listcapabilities;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.CapabilityDetail;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import com.onclass.capability.model.capability.query.CapabilityQuery;
import com.onclass.capability.model.page.Page;
import com.onclass.capability.model.technology.Technology;
import com.onclass.capability.model.technology.gateways.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ListCapabilitiesUseCase {

    private final CapabilityRepository capabilityRepository;
    private final TechnologyGateway technologyGateway;

    public Mono<Page<CapabilityDetail>> list(Integer page, Integer size, String sortBy, String direction) {
        return Mono.fromSupplier(() -> CapabilityQuery.create(page, size, sortBy, direction))
                .flatMap(capabilityRepository::findPage)
                .flatMap(this::addTechnologies);
    }

    private Mono<Page<CapabilityDetail>> addTechnologies(Page<Capability> page) {
        return findTechnologiesById(page.content())
                .map(technologiesById -> page.map(
                        capability -> CapabilityDetail.from(capability, technologiesById)));
    }

    private Mono<Map<Long, Technology>> findTechnologiesById(List<Capability> capabilities) {
        if (capabilities.isEmpty()) {
            return Mono.just(Map.of());
        }
        List<Long> ids = capabilities.stream()
                .flatMap(capability -> capability.technologyIds().stream())
                .distinct()
                .toList();
        return technologyGateway.findByIds(ids).collectMap(Technology::id);
    }
}
