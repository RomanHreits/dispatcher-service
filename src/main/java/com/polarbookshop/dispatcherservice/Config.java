package com.polarbookshop.dispatcherservice;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.converter.AbstractMessageConverter;
import org.springframework.messaging.converter.MessageConverter;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class Config {

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new AbstractMessageConverter() {
            @Override
            protected boolean supports(@NonNull Class<?> clazz) {
                return clazz.equals(OrderDispatchedMessage.class);
            }

            @Override
            protected OrderDispatchedMessage convertToInternal(
                    @NonNull Object payload, @Nullable MessageHeaders headers, @Nullable Object conversionHint) {
                return (OrderDispatchedMessage) payload;
            }

            @Override
            protected boolean canConvertFrom(@NonNull Message<?> message, @NonNull Class<?> targetClass) {
                if (OrderAcceptedMessage.class.equals(targetClass)) {
                    return true;
                }
                return super.canConvertFrom(message, targetClass);
            }

            @Override
            protected @Nullable OrderAcceptedMessage convertFromInternal(
                    @NonNull Message<?> message, Class<?> targetClass, @Nullable Object conversionHint) {
                return objectMapper.readValue((byte[]) message.getPayload(), OrderAcceptedMessage.class);
            }
        };
    }
}
