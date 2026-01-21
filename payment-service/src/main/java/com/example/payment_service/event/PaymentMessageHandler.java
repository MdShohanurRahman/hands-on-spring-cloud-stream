package com.example.payment_service.event;

import com.example.payment_service.service.PaymentProcessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import java.util.function.Function;

/**
 * Handles incoming order-created events and publishes payment status events.
 */
@Component
@Slf4j
public class PaymentMessageHandler {
    private final PaymentProcessor paymentProcessor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PaymentMessageHandler(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    /**
     * Processes order-created events and returns payment status events.
     * @return Function to handle message transformation
     */
    @Bean
    public Function<Message<String>, Message<String>> orderCreated() {
        return message -> {
            try {
                log.info("Received order-created event: {}", message.getPayload());
                String payload = message.getPayload();
                // Deserialize incoming order event
                OrderCreatedEvent order = objectMapper.readValue(payload, OrderCreatedEvent.class);
                PaymentStatusEvent paymentResult = paymentProcessor.processPayment(order);
                String paymentJson = objectMapper.writeValueAsString(paymentResult);
                // Return as new message: this will be published to payment-status topic
                return MessageBuilder
                        .withPayload(paymentJson)
                        .setHeader("eventType", "PaymentStatus")
                        .setHeader("key", paymentResult.getOrderId())
                        .build();
            } catch (Exception ex) {
                log.error("Failed to process payment event", ex);
                throw new RuntimeException("Failed to process payment", ex);
            }
        };
    }
}