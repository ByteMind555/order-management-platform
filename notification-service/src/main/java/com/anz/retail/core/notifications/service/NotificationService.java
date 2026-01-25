package com.anz.retail.core.notifications.service;

import com.anz.retail.core.notifications.distribution.NotificationChannel;
import com.anz.retail.core.notifications.distribution.channel.NotificationChannelFactory;
import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(NotificationService.class);

    private final NotificationChannelFactory channelFactory;

    public NotificationService(NotificationChannelFactory channelFactory) {
        this.channelFactory = channelFactory;
    }

    public void sendNotification(OrderNotificationPayload payload) {

        NotificationChannel.NotificationType type = mapPreferenceToType(payload.getNotificationPreference());

        NotificationChannel channel = channelFactory.getChannel(type);
        if (channel != null) {
            channel.send(payload);
        } else {
            LOGGER.warn("No channel found for preference={}, orderId={}", payload.getNotificationPreference(), payload.getOrderId());
        }
    }

    private NotificationChannel.NotificationType mapPreferenceToType(String preference) {
        // Map your domain preference to enum
        if ("EMAIL".equalsIgnoreCase(preference)) return NotificationChannel.NotificationType.EMAIL;
        if ("SMS".equalsIgnoreCase(preference)) return NotificationChannel.NotificationType.SMS;

        // Default fallback
        return NotificationChannel.NotificationType.EMAIL;
    }
}
