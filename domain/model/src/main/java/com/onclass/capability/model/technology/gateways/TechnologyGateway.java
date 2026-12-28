package com.onclass.capability.model.technology.gateways;

import com.onclass.capability.model.technology.Technology;
import reactor.core.publisher.Flux;

import java.util.List;

public interface TechnologyGateway {

    Flux<Technology> findByIds(List<Long> ids);
}
