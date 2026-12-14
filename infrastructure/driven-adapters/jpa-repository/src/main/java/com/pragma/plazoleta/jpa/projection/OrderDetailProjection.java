package com.pragma.plazoleta.jpa.projection;

import java.time.LocalDateTime;

public interface OrderDetailProjection {

    Long getId();

    Long getClientId();

    LocalDateTime getDate();

    String getStatus();

    Long getChefId();

    Long getRestaurantId();

    String getDishes();
}
