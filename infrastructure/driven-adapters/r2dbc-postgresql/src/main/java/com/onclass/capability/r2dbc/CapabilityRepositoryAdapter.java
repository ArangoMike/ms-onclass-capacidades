package com.onclass.capability.r2dbc;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.exception.CapabilityAlreadyExistsException;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class CapabilityRepositoryAdapter implements CapabilityRepository {

    private final CapabilityR2dbcRepository repository;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.existsByNameIgnoringCase(name);
    }

    @Override
    public Mono<Capability> save(Capability capability) {
        return repository.save(CapabilityEntity.from(capability))
                .map(entity -> entity.toModel(capability.technologyIds()))
                .flatMap(this::saveTechnologies)
                .as(transactionalOperator::transactional)
                .onErrorMap(DuplicateKeyException.class,
                        error -> new CapabilityAlreadyExistsException(capability.name()));
    }

    private Mono<Capability> saveTechnologies(Capability capability) {
        return repository.addTechnologies(capability.id(), capability.technologyIds().toArray(Long[]::new))
                .thenReturn(capability);
    }
}
