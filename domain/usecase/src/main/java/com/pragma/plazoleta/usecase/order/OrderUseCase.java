package com.pragma.plazoleta.usecase.order;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatusEnum;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrderUseCase {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;

    public Order createOrder(Long restaurantId, List<DishOrder> dishOrders, Long userLoggedId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId);
        if (restaurant == null) {
            throw new DomainException(DomainError.RESTAURANT_NOT_FOUND);
        }
        validateData(userLoggedId);
        validateDishOrder(restaurantId, dishOrders);

        Order order = Order.builder()
                .clientId(userLoggedId)
                .date(LocalDateTime.now())
                .status(OrderStatusEnum.PENDING.getName())
                .restaurantId(restaurantId)
                .build();
        return orderRepository.saveWithDetails(order, dishOrders);
    }

    private void validateData(Long userLoggedId) {
        if (orderRepository.clientHasActiveOrder(userLoggedId)) {
            throw new DomainException(DomainError.CLIENT_HAS_AN_ACTIVE_ORDER);
        }
    }

    private void validateDishOrder(Long restaurantId, List<DishOrder> dishOrders) {
        if (dishOrders == null || dishOrders.isEmpty()) {
            throw new DomainException(DomainError.INVALID_DISHES);
        }
        if (dishOrders.stream()
                .map(DishOrder::getDishId)
                .distinct()
                .count() != dishOrders.size()) {
            throw new DomainException(DomainError.INVALID_DISHES);
        }
        Set<Long> dishesId = dishOrders.stream()
                .map(DishOrder::getDishId)
                .collect(Collectors.toSet());
        List<Dish> dishes = dishRepository.findAllActiveByIdsAndRestaurantId(dishesId, restaurantId);
        if (dishOrders.size() != dishes.size()) {
            throw new DomainException(DomainError.INVALID_DISHES);
        }
    }
}
