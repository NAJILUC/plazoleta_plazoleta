package com.pragma.plazoleta.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResponse {

    private Long id;
    private Long clientId;
    private String date;
    private String status;
    private Long chefId;
    private Long restaurantId;
}
