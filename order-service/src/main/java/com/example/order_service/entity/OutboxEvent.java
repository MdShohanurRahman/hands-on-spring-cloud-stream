package com.example.order_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * JPA entity for outbox events.
 */
@Entity
@Table(name = "outbox_events")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent {
    /** Event ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Event type */
    private String eventType;
    /** Event payload (JSON) */
    @Column(columnDefinition = "TEXT")
    private String payload;
    /** Event creation timestamp */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    /** Whether the event has been sent */
    private boolean sent;
}