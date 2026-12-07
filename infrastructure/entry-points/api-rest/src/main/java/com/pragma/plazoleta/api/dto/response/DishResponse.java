package com.pragma.plazoleta.api.dto.response;

import com.pragma.plazoleta.api.dto.response.common.BasicIdNameResponse;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishResponse {

    private Long id;
    private String name;
    private BasicIdNameResponse category;
    private String description;
    private String price;
    private String urlImage;
    private Boolean active;
}
