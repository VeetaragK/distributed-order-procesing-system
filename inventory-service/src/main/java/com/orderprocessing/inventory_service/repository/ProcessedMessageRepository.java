package com.orderprocessing.inventory_service.repository;
import com.orderprocessing.inventory_service.entity.ProcessedMessage;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedMessageRepository
        extends JpaRepository<ProcessedMessage, String> {

    boolean existsByEventId(String eventId);
}
