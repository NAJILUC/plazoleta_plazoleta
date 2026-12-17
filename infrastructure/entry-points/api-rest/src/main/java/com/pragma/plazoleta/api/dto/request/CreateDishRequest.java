package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDishRequest {

    @NotBlank(message = "Campo obligatorio")
    private String name;
    @NotNull(message = "Campo obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    private Long price;
    @NotBlank(message = "Campo obligatorio")
    private String description;
    @NotBlank(message = "Campo obligatorio")
    private String urlImage;
    @NotNull(message = "Campo obligatorio")
    private Long categoryId;
}
