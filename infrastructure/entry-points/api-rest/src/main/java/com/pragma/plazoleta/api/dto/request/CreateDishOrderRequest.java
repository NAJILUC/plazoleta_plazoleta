package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class CreateDishOrderRequest {

    @NotNull
    private Long dishId;

    @NotNull
    @Min(1)
    private Long quantity;
}