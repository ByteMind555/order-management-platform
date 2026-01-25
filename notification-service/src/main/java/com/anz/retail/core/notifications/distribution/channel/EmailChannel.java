package com.anz.retail.core.notifications.distribution.channel;

import com.anz.retail.core.notifications.distribution.NotificationChannel;
import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import com.anz.retail.core.notifications.event.listener.payload.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailChannel implements NotificationChannel {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailChannel.class);

    @Override
    public void send(OrderNotificationPayload payload) {
        // Real email logic here
        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("        YOUR ORDER UPDATE           \n");
        sb.append("====================================\n");
        sb.append("Hi Customer #").append(payload.getCustomerId()).append(",\n\n");

        // Status-specific message
        switch (payload.getOrderStatus()) {
            case CREATED -> sb.append("Your order has been successfully created.\n");
            case CANCELLED -> sb.append("Your order has been cancelled.\n");
            case COMPLETED -> sb.append("Your order has been completed. Thank you for shopping with us!\n");
            default -> sb.append("Your order status is ").append(payload.getOrderStatus()).append(".\n");
        }

        sb.append("Order ID: ").append(payload.getOrderId()).append("\n\n");
        sb.append("Items:\n");

        payload.getItemDescriptionAndQuantity().forEach((desc, qty) ->
                sb.append(" - ").append(desc).append(" x").append(qty).append("\n")
        );

        sb.append("\nTotal: ").append(NotificationChannel.formatCurrency(payload.getTotalValue())).append("\n\n");

        if (payload.getOrderStatus() == OrderStatus.CREATED) {
            sb.append("We will notify you once your order is shipped.\n");
        }

        sb.append("==============================================\n");

        LOGGER.info("\n#########################          eMail msg          #########################");
        LOGGER.info("\n"+ sb.toString());
    }

    @Override
    public NotificationType getType() {
        return NotificationType.EMAIL;
    }
}
