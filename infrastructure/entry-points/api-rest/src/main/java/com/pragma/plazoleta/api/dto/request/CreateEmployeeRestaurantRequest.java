package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEmployeeRestaurantRequest {

    @NotNull(message = "Campo obligatorio")
    @Min(value = 1, message = "Ingrese un ID valido")
    private Long employeeId;
}
