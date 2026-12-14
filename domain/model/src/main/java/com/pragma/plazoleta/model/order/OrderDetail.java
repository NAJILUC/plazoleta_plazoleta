package com.pragma.plazoleta.model.order;

import com.pragma.plazoleta.model.dishorder.DishOrderDetail;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderDetail {

    private Order order;
    private List<DishOrderDetail> dishes;
}
