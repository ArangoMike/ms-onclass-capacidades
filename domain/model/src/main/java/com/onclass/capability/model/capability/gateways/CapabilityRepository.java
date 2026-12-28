package com.onclass.capability.model.capability.gateways;

import com.onclass.capability.model.capability.Capability;
import reactor.core.publisher.Mono;

public interface CapabilityRepository {

    Mono<Boolean> existsByName(String name);

    Mono<Capability> save(Capability capability);
}
