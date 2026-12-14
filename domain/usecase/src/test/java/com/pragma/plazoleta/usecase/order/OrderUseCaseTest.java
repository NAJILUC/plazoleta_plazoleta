
package com.pragma.plazoleta.usecase.order;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderStatusEnum;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private DishRepository dishRepository;

    @Mock
    private EmployeeRestaurantRepository employeeRestaurantRepository;

    @InjectMocks
    private OrderUseCase orderUseCase;

    private Long restaurantId;
    private Long userLoggedId;
    private List<DishOrder> dishOrders;
    private List<Dish> dishes;
    private Restaurant restaurant;
    private EmployeeRestaurant employeeRestaurant;
    private Long employeeId;
    private Long employeeRestaurantId;
    private Long orderId;
    private Order order;

    @BeforeEach
    void setup() {
        restaurantId = 1L;
        userLoggedId = 10L;
        restaurant = mock(Restaurant.class);

        dishOrders = List.of(
                DishOrder.builder()
                        .dishId(100L)
                        .quantity(2L)
                        .build(),
                DishOrder.builder()
                        .dishId(200L)
                        .quantity(1L)
                        .build()
        );

        dishes = List.of(
                mock(Dish.class),
                mock(Dish.class)
        );

        employeeId = 30L;
        employeeRestaurantId = 5L;
        employeeRestaurant = mock(EmployeeRestaurant.class);
        orderId = 50L;
        order = mock(Order.class);
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        // Given
        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(orderRepository.clientHasActiveOrder(userLoggedId)).thenReturn(false);
        when(dishRepository.findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId)).thenReturn(dishes);
        when(orderRepository.saveWithDetails(any(Order.class), eq(dishOrders)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Order createdOrder = orderUseCase.createOrder(restaurantId, dishOrders, userLoggedId);

        // Then
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);

        verify(orderRepository).saveWithDetails(
                orderCaptor.capture(), eq(dishOrders));

        Order savedOrder = orderCaptor.getValue();

        assertEquals(userLoggedId, savedOrder.getClientId());
        assertEquals(restaurantId, savedOrder.getRestaurantId());
        assertEquals(OrderStatusEnum.PENDING.getName(), savedOrder.getStatus());
        assertSame(savedOrder, createdOrder);

        verify(restaurantRepository).findById(restaurantId);
        verify(orderRepository).clientHasActiveOrder(userLoggedId);
        verify(dishRepository).findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId);
        verifyNoMoreInteractions(orderRepository, restaurantRepository, dishRepository);
    }

    @Test
    void shouldThrowExceptionWhenRestaurantDoesNotExist() {
        // Given
        when(restaurantRepository.findById(restaurantId)).thenReturn(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.createOrder(
                        restaurantId, dishOrders, userLoggedId)
        );

        assertEquals(DomainError.RESTAURANT_NOT_FOUND, exception.getError());

        verify(restaurantRepository).findById(restaurantId);
        verifyNoInteractions(orderRepository, dishRepository);
    }

    @Test
    void shouldThrowExceptionWhenClientHasActiveOrder() {
        // Given
        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(orderRepository.clientHasActiveOrder(userLoggedId)).thenReturn(true);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.createOrder(
                        restaurantId, dishOrders, userLoggedId)
        );

        assertEquals(DomainError.CLIENT_HAS_AN_ACTIVE_ORDER, exception.getError());
        verify(restaurantRepository).findById(restaurantId);
        verify(orderRepository).clientHasActiveOrder(userLoggedId);
        verifyNoInteractions(dishRepository);
        verify(orderRepository, never()).saveWithDetails(any(), any());
    }

    @Test
    void shouldThrowExceptionWhenDishOrdersContainDuplicates() {
        // Given
        List<DishOrder> duplicatedDishes = List.of(
                DishOrder.builder()
                        .dishId(100L)
                        .quantity(2L)
                        .build(),
                DishOrder.builder()
                        .dishId(100L)
                        .quantity(3L)
                        .build()
        );

        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(orderRepository.clientHasActiveOrder(userLoggedId)).thenReturn(false);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.createOrder(
                        restaurantId, duplicatedDishes, userLoggedId)
        );

        assertEquals(DomainError.INVALID_DISHES, exception.getError());
        verify(dishRepository, never()).findAllActiveByIdsAndRestaurantId(any(), any());
        verify(orderRepository, never()).saveWithDetails(any(), any());
    }

    @Test
    void shouldThrowExceptionWhenSomeDishesAreInvalid() {
        // Given
        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(orderRepository.clientHasActiveOrder(userLoggedId)).thenReturn(false);
        when(dishRepository.findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId)).thenReturn(List.of(mock(Dish.class)));

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.createOrder(
                        restaurantId, dishOrders, userLoggedId)
        );

        assertEquals(DomainError.INVALID_DISHES, exception.getError());
        verify(dishRepository).findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId);
        verify(orderRepository, never()).saveWithDetails(any(), any());
    }

    @Test
    void shouldFindOrdersSuccessfully() {
        // Given
        int page = 0;
        int size = 10;
        String orderBy = "fecha";
        String order = "ASC";
        String orderStatus = OrderStatusEnum.PENDING.getName();

        PageResult<OrderDetail> expectedResult = mock(PageResult.class);

        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findOrdersByRestaurantAndStatus(page, size, orderBy, order, employeeRestaurantId, orderStatus)).thenReturn(expectedResult);

        // When
        PageResult<OrderDetail> result = orderUseCase.findOrders(page, size, orderBy, order, employeeId, orderStatus);

        // Then
        assertSame(expectedResult, result);
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(employeeRestaurant).getRestaurantId();
        verify(orderRepository).findOrdersByRestaurantAndStatus(page, size, orderBy, order, employeeRestaurantId, orderStatus);
    }

    @Test
    void shouldFindOrdersWithoutStatusFilter() {
        // Given
        int page = 0;
        int size = 10;
        String orderBy = "fecha";
        String order = "ASC";
        String orderStatus = null;

        PageResult<OrderDetail> expectedResult = mock(PageResult.class);

        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findOrdersByRestaurantAndStatus(page, size, orderBy, order, employeeRestaurantId, null)).thenReturn(expectedResult);

        // When
        PageResult<OrderDetail> result = orderUseCase.findOrders(page, size, orderBy, order, employeeId, orderStatus);

        // Then
        assertSame(expectedResult, result);
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(orderRepository).findOrdersByRestaurantAndStatus(page, size, orderBy, order, employeeRestaurantId, null);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsNotAssociatedToRestaurant() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.findOrders(
                        0, 10, "fecha", "ASC", employeeId, null
                )
        );

        assertEquals(DomainError.UNRELATED_EMPLOYEE, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
    }

    @Test
    void shouldThrowExceptionWhenOrderStatusIsInvalid() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);

        String invalidStatus = "INVALID_STATUS";

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.findOrders(
                        0, 10, "fecha", "ASC", employeeId, invalidStatus
                )
        );

        // Then
        assertEquals(DomainError.INVALID_ORDER_STATUS, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
    }

    @Test
    void shouldAcceptOrderStatusIgnoringCase() {
        // Given
        String status = "pendiente";

        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);

        PageResult<OrderDetail> expectedResult = mock(PageResult.class);

        when(orderRepository.findOrdersByRestaurantAndStatus(0, 10, "fecha", "ASC", employeeRestaurantId, "PENDIENTE")).thenReturn(expectedResult);

        // When
        PageResult<OrderDetail> result = orderUseCase.findOrders(
                0, 10, "fecha", "ASC", employeeId, status
        );

        // Then
        assertSame(expectedResult, result);
        verify(orderRepository).findOrdersByRestaurantAndStatus(0, 10, "fecha", "ASC", employeeRestaurantId, "PENDIENTE");
    }

    @Test
    void shouldAssignOrderSuccessfully() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(order.getChefId()).thenReturn(null);
        when(orderRepository.assignOrder(orderId, employeeId, employeeRestaurantId)).thenReturn(1);

        // When
        assertDoesNotThrow(() -> orderUseCase.assignOrder(orderId, employeeId));

        // Then
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(employeeRestaurant, times(2)).getRestaurantId();
        verify(orderRepository).findById(orderId);
        verify(order).getRestaurantId();
        verify(order).getStatus();
        verify(order).getChefId();
        verify(orderRepository).assignOrder(orderId, employeeId, employeeRestaurantId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsNotAssociatedWhileAssigningOrder() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.UNRELATED_EMPLOYEE, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExistWhileAssigning() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_NOT_FOUND, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).assignOrder(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenOrderBelongsToAnotherRestaurant() {
        // Given
        Long anotherRestaurantId = 99L;
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(anotherRestaurantId);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_FROM_ANOTHER_RESTAURANT, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).assignOrder(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotPending() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.IN_PREPARATION.getName());

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.INVALID_ORDER_STATUS, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getStatus();
        verify(orderRepository, never()).assignOrder(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsAlreadyAssigned() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(order.getChefId()).thenReturn(20L);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_ALREADY_ASSIGN, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getChefId();
        verify(orderRepository, never()).assignOrder(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenOrderCannotBeAssignedConcurrently() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(order.getChefId()).thenReturn(null);
        when(orderRepository.assignOrder(orderId, employeeId, employeeRestaurantId)).thenReturn(0);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_CANNOT_BE_ASSIGNED, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(orderRepository).assignOrder(orderId, employeeId, employeeRestaurantId);
        verify(orderRepository, never()).save(any());
    }
}
