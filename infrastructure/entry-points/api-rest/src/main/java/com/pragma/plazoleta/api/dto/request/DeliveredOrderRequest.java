package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliveredOrderRequest {

    @NotBlank(message = "Campo obligatorio")
    private String pin;
}
