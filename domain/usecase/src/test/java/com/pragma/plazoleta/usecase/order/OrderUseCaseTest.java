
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @InjectMocks
    private OrderUseCase orderUseCase;

    private Long restaurantId;
    private Long userLoggedId;
    private List<DishOrder> dishOrders;
    private List<Dish> dishes;
    private Restaurant restaurant;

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
}
