package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.dao.entity.EventStatus;
import com.anz.retail.core.order.dao.repository.CustomerOrderEventRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CustomerOrderEventProcessor {

    private static final int MAX_RETRY = 5;
    private static final int RETRY_DELAY_SECONDS = 30;

    private final CustomerOrderEventRepository eventRepository;
    private final CustomerOrderPublisher publisher;

    public CustomerOrderEventProcessor(
            CustomerOrderEventRepository eventRepository,
            CustomerOrderPublisher publisher
    ) {
        this.eventRepository = eventRepository;
        this.publisher = publisher;
    }

    public void process(CustomerOrderEvent event, LocalDateTime now) {
        try {
            markProcessing(event, now);
            publisher.publish(event);
            markSuccess(event);
        } catch (Exception ex) {
            handleFailure(event, ex);
        }
    }

    private void markProcessing(CustomerOrderEvent event, LocalDateTime now) {
        event.setStatus(EventStatus.PROCESSING);
        event.setNextRetryAt(now.plusSeconds(RETRY_DELAY_SECONDS));
        event.setTimeUpdated(now);
        eventRepository.saveAndFlush(event);
    }

    private void markSuccess(CustomerOrderEvent event) {
        event.setStatus(EventStatus.SENT);
        event.setRetryCount(event.getRetryCount() + 1);
        event.setNextRetryAt(null);
        event.setTimeUpdated(LocalDateTime.now());
        eventRepository.saveAndFlush(event);
    }

    private void handleFailure(CustomerOrderEvent event, Exception ex) {
        event.setRetryCount(event.getRetryCount() + 1);
        event.setTimeUpdated(LocalDateTime.now());

        if (event.getRetryCount() >= MAX_RETRY) {
            event.setStatus(EventStatus.FAILED);
            event.setNextRetryAt(null);
        } else {
            event.setStatus(EventStatus.RETRY);
        }

        eventRepository.saveAndFlush(event);
    }
}
