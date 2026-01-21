package com.example.order_service.event;

import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import java.util.function.Consumer;

@Component
@Slf4j
public class PaymentStatusEventHandler {
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PaymentStatusEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Bean
    public Consumer<Message<String>> paymentStatus() {
        return (message) -> {
            try {
                String payload = message.getPayload();
                PaymentStatusEvent event = objectMapper.readValue(payload, PaymentStatusEvent.class);
                Order order = orderRepository.findById(event.getOrderId()).orElse(null);
                if (order != null) {
                    order.setStatus(event.getStatus());
                    orderRepository.save(order);
                    log.info("Order {} status updated to {}", event.getOrderId(), event.getStatus());
                } else {
                    log.warn("Order {} not found for payment status update", event.getOrderId());
                }
            } catch (Exception ex) {
                log.error("Failed to process payment status event", ex);
            }
        };
    }
}
