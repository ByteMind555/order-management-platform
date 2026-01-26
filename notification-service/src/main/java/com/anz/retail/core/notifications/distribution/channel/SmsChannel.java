package com.anz.retail.core.notifications.distribution.channel;

import com.anz.retail.core.notifications.distribution.NotificationChannel;
import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import com.anz.retail.core.notifications.event.listener.payload.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsChannel implements NotificationChannel {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmsChannel.class);

    @Override
    public void send(OrderNotificationPayload payload) {
        // Real SMS logic here
        StringBuilder sb = new StringBuilder();
        sb.append("\n#########################          SMS content to: "+payload.getCustomerPhone()+"       #########################\n\n");
        sb.append("Dear ").append(payload.getCustomerName()).append(" , your ");
        sb.append("Order #").append(payload.getOrderId()).append(" is ");

        // Status-specific message
        switch (payload.getOrderStatus()) {
            case CREATED -> sb.append("CREATED successfully");
            case CANCELLED -> sb.append("CANCELLED");
            case COMPLETED -> sb.append("COMPLETED. Thank you!");
            default -> sb.append(payload.getOrderStatus());
        }
        sb.append(". ");

        sb.append("Items: ");
        payload.getItemDescriptionAndQuantity().forEach((desc, qty) ->
                sb.append(desc).append(" x").append(qty).append(", ")
        );

        if (!payload.getItemDescriptionAndQuantity().isEmpty()) {
            sb.setLength(sb.length() - 2); // remove last comma
        }

        sb.append(". Total: ").append(NotificationChannel.formatCurrency(payload.getTotalValue())).append(" "+payload.getCurrency()).append(".");

        if (payload.getOrderStatus() == OrderStatus.CREATED) {
            sb.append(" We will notify you once shipped. Thank you!");
        }

        sb.append("\n\n#########################          SMS content end          #########################\n\n");
        LOGGER.info("\n" +sb.toString());
    }

    @Override
    public NotificationType getType() {
        return NotificationType.SMS;
    }
}
