package com.pragma.plazoleta.model.order.gateways;

import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderEmployee;
import com.pragma.plazoleta.model.pagination.PageResult;

import java.util.List;

public interface OrderRepository {

    boolean clientHasActiveOrder(Long clientId);

    Order saveWithDetails(Order order, List<DishOrder> dishOrders);

    PageResult<OrderDetail> findOrdersByRestaurantAndStatus(int page, int size, String orderBy, String order,
                                                            Long restaurantId, String status);

    Order findById(Long orderId);

    Order save(Order order);

    int assignOrder(Long orderId, Long chefId, Long restaurantId);

    List<OrderEmployee> findOrdersByRestaurantIdAndStatus(Long restaurantId, String status);
}
