package com.pragma.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantListResponse {

    private Long id;
    private String name;
    private String urlLogo;
}
