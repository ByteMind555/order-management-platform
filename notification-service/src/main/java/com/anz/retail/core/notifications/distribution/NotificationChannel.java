package com.anz.retail.core.notifications.distribution;

import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;

import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public interface NotificationChannel {

    void send(OrderNotificationPayload payload);

    NotificationType getType();

    enum NotificationType {
        EMAIL, SMS
    }

    static String formatCurrency(java.math.BigDecimal value) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        currencyFormat.setMaximumFractionDigits(2);
        currencyFormat.setRoundingMode(RoundingMode.HALF_UP);
        return currencyFormat.format(value);
    }
}
