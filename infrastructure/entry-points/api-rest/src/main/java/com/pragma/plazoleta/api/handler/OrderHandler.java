package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateOrderRequest;
import com.pragma.plazoleta.api.dto.request.DeliveredOrderRequest;
import com.pragma.plazoleta.api.dto.response.OrderDetailResponse;
import com.pragma.plazoleta.api.dto.response.OrderEmployeeResponse;
import com.pragma.plazoleta.api.dto.response.OrderResponse;
import com.pragma.plazoleta.api.dto.response.common.PageResponse;
import com.pragma.plazoleta.api.mapper.request.DishOrderRequestMapper;
import com.pragma.plazoleta.api.mapper.response.OrderResponseMapper;
import com.pragma.plazoleta.api.mapper.response.common.PageResponseMapper;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderEmployee;
import com.pragma.plazoleta.model.pagination.PageResult;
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

    public PageResponse<OrderDetailResponse> getOrders(int page, int size, String orderBy, String order, Long userLogged, String orderStatus) {
        PageResult<OrderDetail> orders = orderUseCase.findOrders(page, size, orderBy, order, userLogged, orderStatus);
        return PageResponseMapper.toResponse(orders, orderResponseMapper::toOrderDetailResponse);
    }

    public void assignOrder(Long orderId, Long userLoggedId) {
        orderUseCase.assignOrder(orderId, userLoggedId);
    }

    public void markAsReady(Long orderId, Long userLoggedId) {
        orderUseCase.markAsReady(orderId, userLoggedId);
    }

    public void markAsDelivered(Long orderId, Long userLoggedId, DeliveredOrderRequest deliveredOrderRequest){
        orderUseCase.markAsDelivered(orderId, userLoggedId, deliveredOrderRequest.getPin());
    }

    public void cancelOrder(Long orderId, Long userLoggedId){
        orderUseCase.cancelOrder(orderId, userLoggedId);
    }

    public List<OrderEmployeeResponse> findOrderEmployeeByOwner(Long userLoggedId) {
        List<OrderEmployee> orderEmployees = orderUseCase.findOrderEmployeeByOwner(userLoggedId);
        return orderEmployees.stream()
                .map(orderResponseMapper::toOrderEmployeeResponse)
                .toList();
    }
}
