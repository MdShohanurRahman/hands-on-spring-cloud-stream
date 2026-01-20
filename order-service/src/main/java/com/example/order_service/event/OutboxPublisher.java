package com.example.order_service.event;

import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
@Slf4j
public class OutboxPublisher {
    private final OutboxEventRepository outboxRepo;

    public OutboxPublisher(OutboxEventRepository outboxRepo) {
        this.outboxRepo = outboxRepo;
    }

    /*
    instead of Supplier, you can use StreamBridge directly:
    @Autowired
    StreamBridge streamBridge;
    streamBridge.send("orderCreated-out-0",eventPayload);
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
            return null;
        };
    }

    /*
    Optionally, use @Scheduled fixedRate for batch publishing
    @Scheduled(fixedRate = 3000)
    public void publishPendingEvents() {
        // Optionally trigger the Supplier bean above or publish events in batch
    }*/
}