package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateOrderRequest;
import com.pragma.plazoleta.api.dto.response.OrderResponse;
import com.pragma.plazoleta.api.mapper.request.DishOrderRequestMapper;
import com.pragma.plazoleta.api.mapper.response.OrderResponseMapper;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.usecase.order.OrderUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderHandler {

    private final OrderUseCase orderUseCase;
    private final DishOrderRequestMapper dishOrderRequestMapper;
    private final OrderResponseMapper orderResponseMapper;

    public OrderResponse createOrder(CreateOrderRequest createOrderRequest, Long userLoggedId) {
        List<DishOrder> dishesOrders = dishOrderRequestMapper.toDishOrderList(createOrderRequest.getDishes());
        Order order = orderUseCase.createOrder(createOrderRequest.getRestaurantId(), dishesOrders, userLoggedId);
        return orderResponseMapper.toOrderResponse(order);
    }
}
