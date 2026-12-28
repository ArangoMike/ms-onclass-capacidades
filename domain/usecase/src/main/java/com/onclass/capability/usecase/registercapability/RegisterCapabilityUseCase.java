package com.onclass.capability.usecase.registercapability;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.exception.CapabilityAlreadyExistsException;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import com.onclass.capability.model.technology.Technology;
import com.onclass.capability.model.technology.exception.TechnologiesNotFoundException;
import com.onclass.capability.model.technology.gateways.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class RegisterCapabilityUseCase {

    private final CapabilityRepository capabilityRepository;
    private final TechnologyGateway technologyGateway;

    public Mono<Capability> register(String name, String description, List<Long> technologyIds) {
        return Mono.fromSupplier(() -> Capability.create(name, description, technologyIds))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(this::ensureTechnologiesExist)
                .flatMap(capabilityRepository::save);
    }

    private Mono<Capability> ensureNameIsAvailable(Capability capability) {
        return capabilityRepository.existsByName(capability.name())
                .flatMap(exists -> Boolean.TRUE.equals(exists)
                        ? Mono.error(new CapabilityAlreadyExistsException(capability.name()))
                        : Mono.just(capability));
    }

    private Mono<Capability> ensureTechnologiesExist(Capability capability) {
        return technologyGateway.findByIds(capability.technologyIds())
                .map(Technology::id)
                .collect(Collectors.toSet())
                .map(existingIds -> findMissingIds(capability, existingIds))
                .flatMap(missingIds -> missingIds.isEmpty()
                        ? Mono.just(capability)
                        : Mono.error(new TechnologiesNotFoundException(missingIds)));
    }

    private static List<Long> findMissingIds(Capability capability, Set<Long> existingIds) {
        return capability.technologyIds().stream()
                .filter(id -> !existingIds.contains(id))
                .toList();
    }
}
