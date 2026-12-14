package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    @NotNull
    private Long restaurantId;

    @NotEmpty
    private List<@Valid CreateDishOrderRequest> dishes;
}
