package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDishRequest {

    @Min(value = 1, message = "El precio debe ser mayor a 0")
    private Long price;
    private String description;
    @NotNull(message = "Campo obligatorio")
    private Long ownerId;
}
