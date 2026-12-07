package com.pragma.plazoleta.api.dto.response.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private Long ownerId;
    private String cellphone;
    private String urlLogo;
    private String nit;
}
