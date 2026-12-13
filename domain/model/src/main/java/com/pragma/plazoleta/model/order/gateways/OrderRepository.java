package com.pragma.plazoleta.model.order.gateways;

import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.order.Order;

import java.util.List;

public interface OrderRepository {

    boolean clientHasActiveOrder(Long clientId);

    Order saveWithDetails(Order order, List<DishOrder> dishOrders);
}
