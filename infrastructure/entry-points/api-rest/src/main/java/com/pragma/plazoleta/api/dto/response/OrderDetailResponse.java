package com.pragma.plazoleta.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDetailResponse {

    private OrderResponse order;
    private List<DishOrderDetailResponse> dishes;
}
