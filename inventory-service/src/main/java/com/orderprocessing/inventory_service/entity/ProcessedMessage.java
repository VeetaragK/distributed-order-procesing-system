
package com.orderprocessing.inventory_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "processed_messages")
public class ProcessedMessage {

    @Id
    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    public ProcessedMessage() {}

    public ProcessedMessage(String eventId) {
        this.eventId = eventId;
        this.processedAt = LocalDateTime.now();
    }

    public String getEventId() {
        return eventId;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
}
