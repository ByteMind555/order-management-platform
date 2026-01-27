package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.dao.entity.EventStatus;
import com.anz.retail.core.order.dao.repository.CustomerOrderEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerOrderEventProcessorTest {

    @Mock
    private CustomerOrderEventRepository eventRepository;

    @Mock
    private CustomerOrderPublisher publisher;

    @InjectMocks
    private CustomerOrderEventProcessor processor;

    private CustomerOrderEvent event;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        event = new CustomerOrderEvent();
        event.setRetryCount(0);
        event.setStatus(EventStatus.PENDING);
        now = LocalDateTime.of(2026, 1, 27, 10, 0, 0);
    }

    @Test
    void process_successfulPublish_shouldMarkEventAsSent() throws Exception {
        // Arrange
        doNothing().when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        ArgumentCaptor<CustomerOrderEvent> eventCaptor = ArgumentCaptor.forClass(CustomerOrderEvent.class);

        verify(eventRepository, times(2)).saveAndFlush(eventCaptor.capture());

        // mark as sent
        CustomerOrderEvent sentEvent = eventCaptor.getAllValues().get(1);
        assertThat(sentEvent.getStatus()).isEqualTo(EventStatus.SENT);
        assertThat(sentEvent.getRetryCount()).isEqualTo(1);
        assertThat(sentEvent.getNextRetryAt()).isNull();
        assertThat(sentEvent.getTimeUpdated()).isNotNull();

        verify(publisher).publish(event);
    }

    @Test
    void process_publisherThrowsException_shouldMarkEventAsRetry() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Publisher error")).when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        ArgumentCaptor<CustomerOrderEvent> eventCaptor = ArgumentCaptor.forClass(CustomerOrderEvent.class);
        verify(eventRepository, times(2)).saveAndFlush(eventCaptor.capture());

        // Mark as retry
        CustomerOrderEvent retryEvent = eventCaptor.getAllValues().get(1);
        assertThat(retryEvent.getStatus()).isEqualTo(EventStatus.RETRY);
        assertThat(retryEvent.getRetryCount()).isEqualTo(1);
        assertThat(retryEvent.getTimeUpdated()).isNotNull();

        verify(publisher).publish(event);
    }

    @Test
    void process_maxRetriesReached_shouldMarkEventAsFailed() throws Exception {
        // Arrange
        event.setRetryCount(4); // One more retry will reach MAX_RETRY (5)
        doThrow(new RuntimeException("Publisher error")).when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        ArgumentCaptor<CustomerOrderEvent> eventCaptor = ArgumentCaptor.forClass(CustomerOrderEvent.class);
        verify(eventRepository, times(2)).saveAndFlush(eventCaptor.capture());

        CustomerOrderEvent failedEvent = eventCaptor.getAllValues().get(1);
        assertThat(failedEvent.getStatus()).isEqualTo(EventStatus.FAILED);
        assertThat(failedEvent.getRetryCount()).isEqualTo(5);
        assertThat(failedEvent.getNextRetryAt()).isNull();
        assertThat(failedEvent.getTimeUpdated()).isNotNull();
    }

    @Test
    void process_retryCount3_shouldStillBeRetry() throws Exception {
        // Arrange
        event.setRetryCount(3);
        doThrow(new RuntimeException("Publisher error")).when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        ArgumentCaptor<CustomerOrderEvent> eventCaptor = ArgumentCaptor.forClass(CustomerOrderEvent.class);
        verify(eventRepository, times(2)).saveAndFlush(eventCaptor.capture());

        CustomerOrderEvent retryEvent = eventCaptor.getAllValues().get(1);
        assertThat(retryEvent.getStatus()).isEqualTo(EventStatus.RETRY);
        assertThat(retryEvent.getRetryCount()).isEqualTo(4);
        assertThat(retryEvent.getTimeUpdated()).isNotNull();
    }

    @Test
    void process_exceptionDuringPublish_shouldIncrementRetryCount() throws Exception {
        // Arrange
        event.setRetryCount(2);
        doThrow(new RuntimeException("Test exception")).when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        assertThat(event.getRetryCount()).isEqualTo(3);
    }

    @Test
    void process_successfulPublish_shouldClearNextRetryAt() throws Exception {
        // Arrange
        event.setNextRetryAt(now.plusSeconds(60));
        doNothing().when(publisher).publish(event);

        // Act
        processor.process(event, now);

        // Assert
        ArgumentCaptor<CustomerOrderEvent> eventCaptor = ArgumentCaptor.forClass(CustomerOrderEvent.class);
        verify(eventRepository, times(2)).saveAndFlush(eventCaptor.capture());

        CustomerOrderEvent sentEvent = eventCaptor.getAllValues().get(1);
        assertThat(sentEvent.getNextRetryAt()).isNull();
    }
}