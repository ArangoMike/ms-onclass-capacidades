package com.onclass.capability.r2dbc;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface CapabilityR2dbcRepository extends ReactiveCrudRepository<CapabilityEntity, Long> {

    @Query("SELECT EXISTS (SELECT 1 FROM capabilities WHERE lower(name) = lower(:name))")
    Mono<Boolean> existsByNameIgnoringCase(@Param("name") String name);

    @Modifying
    @Query("INSERT INTO capability_technologies (capability_id, technology_id) "
            + "SELECT :capabilityId, unnest(:technologyIds)")
    Mono<Void> addTechnologies(@Param("capabilityId") Long capabilityId,
                               @Param("technologyIds") Long[] technologyIds);
}
