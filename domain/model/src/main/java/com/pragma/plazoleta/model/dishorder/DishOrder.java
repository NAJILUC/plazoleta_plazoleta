package com.pragma.plazoleta.model.dishorder;

import com.pragma.plazoleta.model.dish.Dish;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class DishOrder {

    private Long id;
    private Long orderId;
    private Dish dish;
    private Long quantity;
}
