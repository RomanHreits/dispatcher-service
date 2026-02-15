package com.polarbookshop.dispatcherservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.function.context.FunctionCatalog;
import org.springframework.cloud.function.context.test.FunctionalSpringBootTest;
import org.springframework.messaging.Message;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.function.Function;

@FunctionalSpringBootTest
public class DispatchingFunctionsIntegrationTests {
    @Autowired
    FunctionCatalog functionCatalog; // function registry to retrieve functions by name

    @Test
    public void packAndLabelOrderTest() {
        // Given
        Long orderId = 12345L;

        // When
        Function<OrderAcceptedMessage, Flux<Message<OrderDispatchedMessage>>> packAndLabelOrder =
                functionCatalog.lookup(Function.class, "pack|label");

        // Then
        StepVerifier.create(packAndLabelOrder.apply(new OrderAcceptedMessage(orderId)))
                .expectNextMatches(message -> {
                    OrderDispatchedMessage payload = message.getPayload();
                    return payload.orderId().equals(orderId);
                })
                .verifyComplete();
    }
}
