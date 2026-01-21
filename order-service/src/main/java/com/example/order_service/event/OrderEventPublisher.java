package com.example.order_service.event;

import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * Publishes outbox events to the message stream.
 * Handles marking events as sent and building the message payload.
 * <p>
 * Note: For demo purposes. In production, consider error handling and batch processing.
 */
@Component
@Slf4j
public class OrderEventPublisher {
    private final OutboxEventRepository outboxRepo;

    public OrderEventPublisher(OutboxEventRepository outboxRepo) {
        this.outboxRepo = outboxRepo;
    }

    /**
     * Supplier bean for order-created events. Publishes the first unsent event if available.
     *
     * @return Message<String> with event payload and headers, or null if no event is pending.
     */
    @Bean
    public Supplier<Message<String>> orderCreatedSupplier() {
        return () -> {
            OutboxEvent event = outboxRepo.findBySentFalse().stream()
                    .findFirst().orElse(null);
            if (event != null) {
                // Mark as sent
                event.setSent(true);
                outboxRepo.save(event);
                log.info("Publishing order-created event {}", event.getId());
                return MessageBuilder
                        .withPayload(event.getPayload())
                        .setHeader("eventType", event.getEventType())
                        .setHeader("key", event.getId())
                        .build();
            }
            log.debug("No pending outbox events to publish.");
            return null;
        };
    }

    // TODO: Optionally, implement batch publishing using @Scheduled(fixedRate = 3000)
    // public void publishPendingEvents() { ... }
}