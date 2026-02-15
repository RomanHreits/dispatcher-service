package com.polarbookshop.dispatcherservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.function.context.test.FunctionalSpringBootTest;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

@FunctionalSpringBootTest
@Import(TestChannelBinderConfiguration.class)
public class FunctionStreamingIntegrationTests {

    @Autowired
    private InputDestination inputDestination; // test binder's input destination to send messages to the function

    @Autowired
    private OutputDestination outputDestination; // test binder's output destination to receive messages from the function

    @Test
    public void whenOrderAcceptedThenDispatched() throws Exception {
        // Given
        Long orderId = 12345L;

        Message<OrderAcceptedMessage> inputMessage =
                MessageBuilder.withPayload(new OrderAcceptedMessage(orderId)).build();

        Message<OrderDispatchedMessage> expectedOutputMessage =
                MessageBuilder.withPayload(new OrderDispatchedMessage(orderId)).build();

        // When
        inputDestination.send(inputMessage);

        // Then
        Message<?> receive = outputDestination.receive();
        assert receive != null; // assert that we received a message from the output destination

        OrderDispatchedMessage actualOutputMessage = (OrderDispatchedMessage) receive.getPayload();
        assert actualOutputMessage.equals(expectedOutputMessage.getPayload()); // assert that the output message has the expected order ID
    }
}
