package com.anz.retail.core.order.event.producer;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CustomerOrderEventScheduler {

    private final CustomerOrderEventService eventService;

    public CustomerOrderEventScheduler(CustomerOrderEventService eventService) {
        this.eventService = eventService;
    }

    @Scheduled(fixedDelay = 5000)
    public void run() {
        eventService.publishPendingEvents();
    }
}
