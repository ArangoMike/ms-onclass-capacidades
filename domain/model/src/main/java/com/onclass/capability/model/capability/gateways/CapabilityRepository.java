package com.onclass.capability.model.capability.gateways;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.query.CapabilityQuery;
import com.onclass.capability.model.page.Page;
import reactor.core.publisher.Mono;

public interface CapabilityRepository {

    Mono<Boolean> existsByName(String name);

    Mono<Capability> save(Capability capability);

    Mono<Page<Capability>> findPage(CapabilityQuery query);
}
