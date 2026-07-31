package com.company.ems.graphql;

import com.company.ems.dto.EmployeeResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class EmployeeEventPublisher {

    private final Sinks.Many<EmployeeResponse> sink = Sinks.many().multicast().onBackpressureBuffer();

    public void publish(EmployeeResponse employee) {
        sink.tryEmitNext(employee);
    }

    public Flux<EmployeeResponse> events() {
        return sink.asFlux();
    }
}
