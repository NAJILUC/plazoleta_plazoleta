
package com.pragma.plazoleta.jpa.mapper;

import com.pragma.plazoleta.jpa.projection.OrderDetailProjection;
import com.pragma.plazoleta.model.dishorder.DishOrderDetail;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderDetailProjectionMapper {

    private final ObjectMapper mapper;

    public OrderDetail toDomain(OrderDetailProjection projection) {
        List<DishOrderDetail> dishes = mapper.readValue(
                projection.getDishes(),
                new TypeReference<>() {
                }
        );

        Order order = Order.builder()
                .id(projection.getId())
                .clientId(projection.getClientId())
                .date(projection.getDate())
                .status(projection.getStatus())
                .chefId(projection.getChefId())
                .restaurantId(projection.getRestaurantId())
                .build();

        return new OrderDetail(order, dishes);
    }
}
