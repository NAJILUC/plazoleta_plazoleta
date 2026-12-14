package com.pragma.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishOrderDetailResponse {

    private Long dishId;
    private Long quantity;
    private String dishName;
}
