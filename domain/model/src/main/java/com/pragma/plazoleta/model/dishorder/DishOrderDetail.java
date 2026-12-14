package com.pragma.plazoleta.model.dishorder;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class DishOrderDetail {

    private String dishId;
    private Long quantity;
    private String dishName;
}
