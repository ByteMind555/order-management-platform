package com.anz.retail.core.notifications.distribution.channel;

import com.anz.retail.core.notifications.distribution.NotificationChannel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class NotificationChannelFactory {

    private final Map<NotificationChannel.NotificationType, NotificationChannel> channelMap;

    public NotificationChannelFactory(List<NotificationChannel> channels) {
        this.channelMap = channels.stream()
                .collect(Collectors.toMap(NotificationChannel::getType, c -> c));
    }

    public NotificationChannel getChannel(NotificationChannel.NotificationType type) {
        return channelMap.get(type);
    }
}
