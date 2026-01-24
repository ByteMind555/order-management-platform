package com.anz.retail.core.order.utils;

import java.util.UUID;

public class OrderUtil {

    private static final String ORDER_ID_PREFIX = "order-";

    public static String generateOrderId() {
        return ORDER_ID_PREFIX + UUID.randomUUID();
    }
}
