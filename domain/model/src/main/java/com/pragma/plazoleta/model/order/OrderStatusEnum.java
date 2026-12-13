package com.pragma.plazoleta.model.order;

import java.util.Arrays;

public enum OrderStatusEnum {
    PENDING("PENDIENTE"),
    IN_PREPARATION("EN_PREPARACION"),
    READY("LISTO"),
    DELIVERED("ENTREGADO"),
    CANCELLED("CANCELADO");

    OrderStatusEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static OrderStatusEnum fromName(String statusName) {
        return Arrays.stream(values())
                .filter(status -> status.getName().equalsIgnoreCase(statusName))
                .findFirst()
                .orElse(null);
    }

    private final String name;
}
