package com.polarbookshop.dispatcherservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;

import java.util.function.Function;

@Configuration
public class DispatchingFunction {
    private static final Logger log = LoggerFactory.getLogger(DispatchingFunction.class);

    @Bean
    public Function<OrderAcceptedMessage, Long> pack() {
        return payload -> {
            log.info("Packing order with id: {}", payload.getOrderId());
            Long orderId = payload.getOrderId();
            log.info("Pack function returning orderId: {}", orderId);
            return orderId;
        };
    }

    @Bean
    public Function<Flux<Long>, Flux<OrderDispatchedMessage>> label() {
        return orderIds -> orderIds.doOnNext(orderId -> log.info("Label function received orderId: {}", orderId))
                .map(orderId -> {
                    log.info("Labeling order with id: {}", orderId);
                    OrderDispatchedMessage message = new OrderDispatchedMessage(orderId);
                    log.info("Label function returning: {}", message);
                    return message;
                })
                .doOnNext(msg -> log.info("Label function emitted: {}", msg))
                .doOnError(ex -> log.error("Label function error", ex))
                .doOnComplete(() -> log.info("Label function completed"));
    }
}
