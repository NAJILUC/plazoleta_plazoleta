package com.pragma.plazoleta.model.order;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Order {

    private Long id;
    private Long clientId;
    private LocalDateTime date;
    private String status;
    private Long chefId;
    private Long restaurantId;
    private String pin;

}
