package com.example.payment_service.event;

import com.example.payment_service.service.PaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.function.Function;

@Component
public class PaymentMessageHandler {
    private final PaymentProcessor paymentProcessor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PaymentMessageHandler(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    @Bean
    public Function<Message<String>, Message<String>> orderCreated() {
        return message -> {
            try {
                String payload = message.getPayload();
                // Deserialize incoming order event
                OrderCreatedEvent order = objectMapper.readValue(payload, OrderCreatedEvent.class);

                PaymentStatusEvent paymentResult = paymentProcessor.processPayment(order);
                String paymentJson = objectMapper.writeValueAsString(paymentResult);

                // Return as new message: this will be published to payment-status topic
                return MessageBuilder
                        .withPayload(paymentJson)
                        .setHeader("eventType", "PaymentStatus")
                        .setHeader("key", paymentResult.orderId)
                        .build();
            } catch (Exception ex) {
                throw new RuntimeException("Failed to process payment", ex);
            }
        };
    }
}