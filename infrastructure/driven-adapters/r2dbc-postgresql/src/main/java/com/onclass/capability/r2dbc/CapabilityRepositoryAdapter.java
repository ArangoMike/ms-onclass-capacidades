package com.onclass.capability.r2dbc;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.exception.CapabilityAlreadyExistsException;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import com.onclass.capability.model.capability.query.CapabilityQuery;
import com.onclass.capability.model.capability.query.SortDirection;
import com.onclass.capability.model.page.Page;
import io.r2dbc.spi.Readable;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class CapabilityRepositoryAdapter implements CapabilityRepository {

    private static final String FIND_PAGE = """
            SELECT c.id, c.name, c.description,
                   array_agg(ct.technology_id ORDER BY ct.technology_id) AS technology_ids
            FROM capabilities c
            JOIN capability_technologies ct ON ct.capability_id = c.id
            GROUP BY c.id
            ORDER BY %s
            LIMIT :size OFFSET :offset
            """;
    private static final String NAME_ORDER = "lower(c.name) COLLATE \"es-x-icu\" ";
    private static final String TECHNOLOGY_COUNT_ORDER = "count(*) ";
    private static final String ASCENDING = "ASC";
    private static final String DESCENDING = "DESC";

    private final CapabilityR2dbcRepository repository;
    private final TransactionalOperator transactionalOperator;
    private final DatabaseClient databaseClient;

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

    @Override
    public Mono<Page<Capability>> findPage(CapabilityQuery query) {
        return Mono.zip(findContent(query), repository.count(),
                (content, total) -> new Page<>(content, query.page(), query.size(), total));
    }

    private Mono<Capability> saveTechnologies(Capability capability) {
        return repository.addTechnologies(capability.id(), capability.technologyIds().toArray(Long[]::new))
                .thenReturn(capability);
    }

    private Mono<List<Capability>> findContent(CapabilityQuery query) {
        return databaseClient.sql(FIND_PAGE.formatted(orderBy(query)))
                .bind("size", query.size())
                .bind("offset", query.offset())
                .map(CapabilityRepositoryAdapter::toCapability)
                .all()
                .collectList();
    }

    private static String orderBy(CapabilityQuery query) {
        String direction = query.direction() == SortDirection.ASCENDING ? ASCENDING : DESCENDING;
        return switch (query.sort()) {
            case NAME -> NAME_ORDER + direction;
            case TECHNOLOGY_COUNT -> TECHNOLOGY_COUNT_ORDER + direction + ", " + NAME_ORDER + ASCENDING;
        };
    }

    private static Capability toCapability(Readable row) {
        Long[] technologyIds = Objects.requireNonNull(row.get("technology_ids", Long[].class));
        return new Capability(row.get("id", Long.class), row.get("name", String.class),
                row.get("description", String.class), List.of(technologyIds));
    }
}
