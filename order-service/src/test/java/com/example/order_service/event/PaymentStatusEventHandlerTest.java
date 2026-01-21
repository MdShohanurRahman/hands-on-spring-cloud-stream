package com.example.order_service.event;

import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PaymentStatusEventHandlerTest {
    private OrderRepository orderRepository;
    private PaymentStatusEventHandler handler;

    @BeforeEach
    void setUp() {
        orderRepository = Mockito.mock(OrderRepository.class);
        handler = new PaymentStatusEventHandler(orderRepository);
    }

    @Test
    void updatesOrderStatus_whenPaymentStatusEventReceived() throws Exception {
        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setStatus("PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        PaymentStatusEvent event = new PaymentStatusEvent(1L, "PAID", "txn123", null, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
        String payload = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(event);
        Message<String> message = MessageBuilder.withPayload(payload).build();
        Consumer<Message<String>> consumer = handler.paymentStatus();

        // Act
        consumer.accept(message);

        // Assert
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("PAID");
    }

    @Test
    void doesNothing_whenOrderNotFound() throws Exception {
        // Arrange
        when(orderRepository.findById(2L)).thenReturn(Optional.empty());
        PaymentStatusEvent event = new PaymentStatusEvent(2L, "FAILED", "txn999", "reason", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
        String payload = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(event);
        Message<String> message = MessageBuilder.withPayload(payload).build();
        Consumer<Message<String>> consumer = handler.paymentStatus();

        // Act
        consumer.accept(message);

        // Assert
        verify(orderRepository, never()).save(any());
    }
}
