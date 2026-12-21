package com.pragma.plazoleta.usecase.order;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.messaging.MessageModel;
import com.pragma.plazoleta.model.messaging.gateways.MessagingGateway;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderEmployee;
import com.pragma.plazoleta.model.order.OrderStatusEnum;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.traceability.CreateTraceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import com.pragma.plazoleta.model.user.BasicUserData;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrderUseCase {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;
    private final EmployeeRestaurantRepository employeeRestaurantRepository;
    private final UserGateway userGateway;
    private final MessagingGateway messagingGateway;
    private final TraceabilityGateway traceabilityGateway;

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

        order = orderRepository.saveWithDetails(order, dishOrders);
        BasicUserData loggedUserData = userGateway.getClientLoggedData();
        CreateTraceability createTraceability = CreateTraceability.builder()
                .orderId(order.getId())
                .clientId(order.getClientId())
                .clientEmail(loggedUserData.getEmail())
                .previousStatus("-")
                .newStatus(order.getStatus())
                .build();
        traceabilityGateway.createTraceability(createTraceability);
        return order;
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

    public PageResult<OrderDetail> findOrders(int page, int size, String orderBy, String order, Long userLoggedId, String orderStatus) {
        EmployeeRestaurant employeeRestaurant = validateEmployeeRestaurant(userLoggedId);
        String normalizedStatus = null;
        if (orderStatus != null) {
            normalizedStatus = orderStatus.toUpperCase(Locale.ROOT);

            List<String> allowedOrderStatus = OrderStatusEnum.getAllOrderStatusNames();

            if (!allowedOrderStatus.contains(normalizedStatus)) {
                throw new DomainException(DomainError.INVALID_ORDER_STATUS);
            }
        }
        return orderRepository.findOrdersByRestaurantAndStatus(page, size, orderBy, order, employeeRestaurant.getRestaurantId(), normalizedStatus);
    }

    public void assignOrder(Long orderId, Long userLoggedId) {
        EmployeeRestaurant employeeRestaurant = validateEmployeeRestaurant(userLoggedId);
        Order order = findOrderById(orderId);
        validateOrderAssignment(order, employeeRestaurant);
        BasicUserData clientUserData = getClientUserData(order.getClientId());
        BasicUserData loggedUserData = userGateway.getClientLoggedData();

        CreateTraceability createTraceability = CreateTraceability.builder()
                .orderId(order.getId())
                .clientId(order.getClientId())
                .clientEmail(clientUserData.getEmail())
                .previousStatus(order.getStatus())
                .employeeId(userLoggedId)
                .employeeEmail(loggedUserData.getEmail())
                .build();

        int affectedRows = orderRepository.assignOrder(orderId, userLoggedId, employeeRestaurant.getRestaurantId());

        if (affectedRows == 0) {
            throw new DomainException(DomainError.ORDER_CANNOT_BE_ASSIGNED);
        }
        createTraceability.setNewStatus(order.getStatus());
        traceabilityGateway.createTraceability(createTraceability);
    }

    private void validateOrderAssignment(Order order, EmployeeRestaurant employeeRestaurant) {
        if (!Objects.equals(order.getRestaurantId(), employeeRestaurant.getRestaurantId())) {
            throw new DomainException(DomainError.ORDER_FROM_ANOTHER_RESTAURANT);
        }
        if (!OrderStatusEnum.PENDING.getName().equalsIgnoreCase(order.getStatus())) {
            throw new DomainException(DomainError.INVALID_ORDER_STATUS);
        }
        if (order.getChefId() != null) {
            throw new DomainException(DomainError.ORDER_ALREADY_ASSIGN);
        }
    }

    private EmployeeRestaurant validateEmployeeRestaurant(Long userLoggedId) {
        EmployeeRestaurant employeeRestaurant = employeeRestaurantRepository.findByEmployeeId(userLoggedId);
        if (employeeRestaurant == null) {
            throw new DomainException(DomainError.UNRELATED_EMPLOYEE);
        }
        return employeeRestaurant;
    }

    public void markAsReady(Long orderId, Long userLoggedId) {
        validateEmployeeRestaurant(userLoggedId);
        Order order = findOrderById(orderId);
        validateOrderReady(order, userLoggedId);
        BasicUserData clientUserData = getClientUserData(order.getClientId());
        BasicUserData loggedUserData = userGateway.getClientLoggedData();
        String newStatus = OrderStatusEnum.READY.getName();

        CreateTraceability createTraceability = CreateTraceability.builder()
                .orderId(order.getId())
                .clientId(order.getClientId())
                .clientEmail(clientUserData.getEmail())
                .previousStatus(order.getStatus())
                .newStatus(newStatus)
                .employeeId(userLoggedId)
                .employeeEmail(loggedUserData.getEmail())
                .build();

        String pin = generatePin();
        order.setPin(pin);
        order.setStatus(newStatus);

        String message = String.format(
                "Hola %s, tu PIN para confirmar el pedido es: %s",
                clientUserData.getFirstName(),
                pin
        );

        MessageModel messageModel = MessageModel.builder()
                .cellphone(clientUserData.getCellphone())
                .message(message)
                .build();

        messagingGateway.sendMessage(messageModel);
        orderRepository.save(order);
        traceabilityGateway.createTraceability(createTraceability);
    }

    private void validateOrderReady(Order order, Long userLoggedId) {
        if (!Objects.equals(order.getChefId(), userLoggedId)) {
            throw new DomainException(DomainError.USER_IS_NOT_THE_CHEF);
        }
        if (!OrderStatusEnum.IN_PREPARATION.getName().equalsIgnoreCase(order.getStatus())) {
            throw new DomainException(DomainError.ORDER_CANNOT_BE_READY);
        }
    }

    private Order findOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new DomainException(DomainError.ORDER_NOT_FOUND);
        }
        return order;
    }

    private String generatePin() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    public void markAsDelivered(Long orderId, Long userLoggedId, String pin) {
        EmployeeRestaurant employeeRestaurant = validateEmployeeRestaurant(userLoggedId);
        Order order = findOrderById(orderId);
        validateOrderToDelivered(order, employeeRestaurant);
        String orderPin = order.getPin();
        if (orderPin == null || !orderPin.equals(pin)) {
            throw new DomainException(DomainError.INVALID_PIN);
        }
        BasicUserData clientUserData = getClientUserData(order.getClientId());
        BasicUserData loggedUserData = userGateway.getClientLoggedData();
        String newStatus = OrderStatusEnum.DELIVERED.getName();

        CreateTraceability createTraceability = CreateTraceability.builder()
                .orderId(order.getId())
                .clientId(order.getClientId())
                .clientEmail(clientUserData.getEmail())
                .previousStatus(order.getStatus())
                .newStatus(newStatus)
                .employeeId(userLoggedId)
                .employeeEmail(loggedUserData.getEmail())
                .build();
        order.setStatus(newStatus);
        orderRepository.save(order);
        traceabilityGateway.createTraceability(createTraceability);
    }

    private void validateOrderToDelivered(Order order, EmployeeRestaurant employeeRestaurant) {
        if (!order.getRestaurantId().equals(employeeRestaurant.getRestaurantId())) {
            throw new DomainException(DomainError.USER_CANNOT_UPDATE_ORDER);
        }
        if (!OrderStatusEnum.READY.getName().equalsIgnoreCase(order.getStatus())) {
            throw new DomainException(DomainError.ORDER_CANNOT_BE_DELIVERED);
        }
    }

    public void cancelOrder(Long orderId, Long userLoggedId) {
        Order order = findOrderById(orderId);
        validateOrderToCancel(order, userLoggedId);

        BasicUserData clientUserData = getClientUserData(order.getClientId());
        String newStatus = OrderStatusEnum.CANCELLED.getName();
        CreateTraceability createTraceability = CreateTraceability.builder()
                .orderId(order.getId())
                .clientId(order.getClientId())
                .clientEmail(clientUserData.getEmail())
                .previousStatus(order.getStatus())
                .newStatus(newStatus)
                .build();
        order.setStatus(newStatus);
        orderRepository.save(order);
        traceabilityGateway.createTraceability(createTraceability);
    }

    private void validateOrderToCancel(Order order, Long userLoggedId) {
        if (!order.getClientId().equals(userLoggedId)) {
            throw new DomainException(DomainError.INVALID_CLIENT);
        }
        if (!OrderStatusEnum.PENDING.getName().equalsIgnoreCase(order.getStatus())) {
            BasicUserData basicUserData = userGateway.getClientLoggedData();
            String message = "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse";
            MessageModel messageModel = MessageModel.builder()
                    .cellphone(basicUserData.getCellphone())
                    .message(message)
                    .build();
            messagingGateway.sendMessage(messageModel);
            throw new DomainException(DomainError.ORDER_CANNOT_BE_CANCEL);
        }
    }

    private BasicUserData getClientUserData(Long clientId) {
        return userGateway.getClientData(clientId);
    }

    public List<OrderEmployee> findOrderEmployeeByOwner(Long userLoggedId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(userLoggedId);
        if (restaurant == null) {
            throw new DomainException(DomainError.USER_HAS_NOT_RESTAURANT);
        }
        return orderRepository.findOrdersByRestaurantIdAndStatus(restaurant.getId(), OrderStatusEnum.DELIVERED.getName());
    }
}
