package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.dao.entity.EventStatus;
import com.anz.retail.core.order.dao.repository.CustomerOrderEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerOrderEventService {

    private final CustomerOrderEventRepository eventRepository;
    private final CustomerOrderEventProcessor processor;

    public CustomerOrderEventService(
            CustomerOrderEventRepository eventRepository,
            CustomerOrderEventProcessor processor
    ) {
        this.eventRepository = eventRepository;
        this.processor = processor;
    }

    @Transactional
    public void publishPendingEvents() {
        LocalDateTime now = LocalDateTime.now();

        List<CustomerOrderEvent> events =
                eventRepository.findByStatusInAndNextRetryAtBefore(
                        List.of(EventStatus.PENDING, EventStatus.RETRY),
                        now
                );

        events.forEach(event -> processor.process(event, now));
    }
}
