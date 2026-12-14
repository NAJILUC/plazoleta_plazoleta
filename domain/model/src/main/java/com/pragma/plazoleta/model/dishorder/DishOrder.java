package com.pragma.plazoleta.model.dishorder;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class DishOrder {

    private Long id;
    private Long orderId;
    private Long dishId;
    private Long quantity;
}
