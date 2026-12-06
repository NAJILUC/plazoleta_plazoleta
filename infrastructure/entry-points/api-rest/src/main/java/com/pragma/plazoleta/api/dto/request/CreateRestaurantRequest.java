package com.pragma.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRestaurantRequest {

    @NotBlank(message = "Campo obligatorio")
    @Pattern(
            regexp = ".*\\p{L}.*",
            message = "El nombre debe contener al menos una letra"
    )
    private String name;
    @NotBlank(message = "Campo obligatorio")
    private String address;
    @NotNull(message = "Campo obligatorio")
    private Long ownerId;
    @NotBlank(message = "Campo obligatorio")
    @Size(max = 13, message = "Maximo 13 caracteres incluido el +")
    @Pattern(
            regexp = "^\\+?[0-9]+$",
            message = "Solo permite valores numericos y el signo + al inicio"
    )
    private String cellphone;
    @NotBlank(message = "Campo obligatorio")
    private String urlLogo;
    @NotBlank(message = "Campo obligatorio")
    @Pattern(
            regexp = "^[0-9]+$",
            message = "Solo permite valores numericos")
    private String nit;
}
