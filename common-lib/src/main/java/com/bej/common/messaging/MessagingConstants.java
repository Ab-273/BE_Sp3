package com.bej.common.messaging;

public final class MessagingConstants {

    private MessagingConstants() {
    }

    // ==================== RABBITMQ ====================
    public static final String DLX_EXCHANGE = "bej.dlx";

    // Order Exchange
    public static final String ORDER_EXCHANGE = "bej.order.exchange";
    public static final String RK_ORDER_CREATED = "order.created";
    public static final String RK_ORDER_CANCELLED = "order.cancelled";
    public static final String RK_REPAIR_ASSIGNED = "repair.assigned";

    public static final String Q_PRODUCT_ORDER_CREATED = "product.order-created.q";
    public static final String Q_PRODUCT_ORDER_CANCELLED = "product.order-cancelled.q";
    public static final String Q_STAFF_REPAIR_TASK = "staff.repair-task.q";

    // Inventory Exchange
    public static final String INVENTORY_EXCHANGE = "bej.inventory.exchange";
    public static final String RK_INVENTORY_RESERVED = "inventory.reserved";
    public static final String RK_INVENTORY_REJECTED = "inventory.rejected";

    public static final String Q_ORDER_INVENTORY_RESERVED = "order.inventory-reserved.q";
    public static final String Q_ORDER_INVENTORY_REJECTED = "order.inventory-rejected.q";

    // User Exchange
    public static final String USER_EXCHANGE = "bej.user.exchange";
    public static final String RK_USER_EMPLOYEE_CREATED = "user.employee.created";
    public static final String RK_USER_PROFILE_UPDATED = "user.profile.updated";

    public static final String Q_STAFF_EMPLOYEE_SYNC = "staff.employee-sync.q";

    // ==================== KAFKA TOPICS ====================
    public static final String TOPIC_PRODUCT_SYNCED = "bej.events.product.synced";
    public static final String TOPIC_ORDER_COMPLETED = "bej.events.order.completed";
    public static final String TOPIC_INVENTORY_AUDIT = "bej.events.inventory.audit";
    public static final String TOPIC_STAFF_ACTIVITY = "bej.events.staff.activity";
}
