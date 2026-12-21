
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
    @Mock
    private UserGateway userGateway;
    @Mock
    private MessagingGateway messagingGateway;
    @Mock
    private TraceabilityGateway traceabilityGateway;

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
        BasicUserData loggedUserData = mock(BasicUserData.class);
        String clientEmail = "cliente@email.com";
        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(orderRepository.clientHasActiveOrder(userLoggedId)).thenReturn(false);
        when(dishRepository.findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId)).thenReturn(dishes);
        when(orderRepository.saveWithDetails(any(Order.class), eq(dishOrders)))
                .thenAnswer(invocation -> {
                    Order savedOrder = invocation.getArgument(0);
                    savedOrder.setId(orderId);
                    return savedOrder;
                });
        when(userGateway.getClientLoggedData()).thenReturn(loggedUserData);
        when(loggedUserData.getEmail()).thenReturn(clientEmail);

        // When
        Order createdOrder = orderUseCase.createOrder(
                restaurantId, dishOrders, userLoggedId
        );

        // Then
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        ArgumentCaptor<CreateTraceability> traceabilityCaptor =
                ArgumentCaptor.forClass(CreateTraceability.class);
        verify(orderRepository).saveWithDetails(orderCaptor.capture(), eq(dishOrders));
        Order savedOrder = orderCaptor.getValue();
        assertEquals(userLoggedId, savedOrder.getClientId());
        assertEquals(restaurantId, savedOrder.getRestaurantId());
        assertEquals(OrderStatusEnum.PENDING.getName(), savedOrder.getStatus());
        assertEquals(orderId, savedOrder.getId());
        assertSame(savedOrder, createdOrder);
        verify(userGateway).getClientLoggedData();
        verify(traceabilityGateway).createTraceability(traceabilityCaptor.capture());
        CreateTraceability traceability = traceabilityCaptor.getValue();
        assertEquals(orderId, traceability.getOrderId());
        assertEquals(userLoggedId, traceability.getClientId());
        assertEquals(clientEmail, traceability.getClientEmail());
        assertEquals("-", traceability.getPreviousStatus());
        assertEquals(OrderStatusEnum.PENDING.getName(), traceability.getNewStatus());
        verify(restaurantRepository).findById(restaurantId);
        verify(orderRepository).clientHasActiveOrder(userLoggedId);
        verify(dishRepository).findAllActiveByIdsAndRestaurantId(Set.of(100L, 200L), restaurantId);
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
        BasicUserData clientData = mock(BasicUserData.class);
        BasicUserData employeeData = mock(BasicUserData.class);
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getId()).thenReturn(orderId);
        when(order.getClientId()).thenReturn(40L);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(order.getChefId()).thenReturn(null);
        when(userGateway.getClientData(40L)).thenReturn(clientData);
        when(clientData.getEmail()).thenReturn("cliente@email.com");
        when(userGateway.getClientLoggedData()).thenReturn(employeeData);
        when(employeeData.getEmail()).thenReturn("empleado@email.com");
        when(orderRepository.assignOrder(orderId, employeeId, employeeRestaurantId)).thenReturn(1);

        // When
        assertDoesNotThrow(() -> orderUseCase.assignOrder(orderId, employeeId));

        // Then
        ArgumentCaptor<CreateTraceability> traceabilityCaptor =
                ArgumentCaptor.forClass(CreateTraceability.class);
        verify(orderRepository).assignOrder(orderId, employeeId, employeeRestaurantId);
        verify(traceabilityGateway).createTraceability(traceabilityCaptor.capture());
        CreateTraceability traceability = traceabilityCaptor.getValue();
        assertEquals(orderId, traceability.getOrderId());
        assertEquals(40L, traceability.getClientId());
        assertEquals("cliente@email.com", traceability.getClientEmail());
        assertEquals(employeeId, traceability.getEmployeeId());
        assertEquals("empleado@email.com", traceability.getEmployeeEmail());
        assertEquals(OrderStatusEnum.PENDING.getName(), traceability.getPreviousStatus());
        assertEquals(OrderStatusEnum.PENDING.getName(), traceability.getNewStatus());
        verify(userGateway).getClientData(40L);
        verify(userGateway).getClientLoggedData();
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
        BasicUserData clientData = mock(BasicUserData.class);
        BasicUserData employeeData = mock(BasicUserData.class);
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getClientId()).thenReturn(40L);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(order.getChefId()).thenReturn(null);
        when(userGateway.getClientData(40L)).thenReturn(clientData);
        when(userGateway.getClientLoggedData()).thenReturn(employeeData);
        when(orderRepository.assignOrder(orderId, employeeId, employeeRestaurantId)).thenReturn(0);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.assignOrder(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_CANNOT_BE_ASSIGNED, exception.getError());
        verify(orderRepository).assignOrder(orderId, employeeId, employeeRestaurantId);
        verify(traceabilityGateway, never()).createTraceability(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldMarkOrderAsReadySuccessfully() {
        // Given
        Long clientId = 40L;
        String firstName = "Paco";
        String cellphone = "3001234567";
        String clientEmail = "cliente@email.com";
        String employeeEmail = "empleado@email.com";
        BasicUserData clientData = mock(BasicUserData.class);
        BasicUserData employeeData = mock(BasicUserData.class);
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getId()).thenReturn(orderId);
        when(order.getChefId()).thenReturn(employeeId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.IN_PREPARATION.getName());
        when(order.getClientId()).thenReturn(clientId);
        when(userGateway.getClientData(clientId)).thenReturn(clientData);
        when(clientData.getFirstName()).thenReturn(firstName);
        when(clientData.getCellphone()).thenReturn(cellphone);
        when(clientData.getEmail()).thenReturn(clientEmail);
        when(userGateway.getClientLoggedData()).thenReturn(employeeData);
        when(employeeData.getEmail()).thenReturn(employeeEmail);

        // When
        assertDoesNotThrow(() -> orderUseCase.markAsReady(orderId, employeeId));

        // Then
        ArgumentCaptor<String> pinCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MessageModel> messageCaptor =
                ArgumentCaptor.forClass(MessageModel.class);
        ArgumentCaptor<CreateTraceability> traceabilityCaptor =
                ArgumentCaptor.forClass(CreateTraceability.class);

        verify(order).setPin(pinCaptor.capture());
        String generatedPin = pinCaptor.getValue();
        assertNotNull(generatedPin);
        assertTrue(generatedPin.matches("\\d{6}"));
        verify(messagingGateway).sendMessage(messageCaptor.capture());
        MessageModel sentMessage = messageCaptor.getValue();
        assertEquals(cellphone, sentMessage.getCellphone());
        assertEquals(
                String.format(
                        "Hola %s, tu PIN para confirmar el pedido es: %s",
                        firstName,
                        generatedPin
                ),
                sentMessage.getMessage()
        );
        verify(order).setStatus(OrderStatusEnum.READY.getName());
        verify(orderRepository).save(order);
        verify(traceabilityGateway).createTraceability(traceabilityCaptor.capture());
        CreateTraceability traceability = traceabilityCaptor.getValue();
        assertEquals(orderId, traceability.getOrderId());
        assertEquals(clientId, traceability.getClientId());
        assertEquals(clientEmail, traceability.getClientEmail());
        assertEquals(employeeId, traceability.getEmployeeId());
        assertEquals(employeeEmail, traceability.getEmployeeEmail());
        assertEquals(OrderStatusEnum.IN_PREPARATION.getName(), traceability.getPreviousStatus());
        assertEquals(OrderStatusEnum.READY.getName(), traceability.getNewStatus());
        verify(userGateway).getClientData(clientId);
        verify(userGateway).getClientLoggedData();
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsNotAssociatedWhileMarkingOrderAsReady() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsReady(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.UNRELATED_EMPLOYEE, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verifyNoInteractions(userGateway, messagingGateway);
        verify(orderRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExistWhileMarkingOrderAsReady() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsReady(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_NOT_FOUND, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(orderRepository).findById(orderId);
        verifyNoInteractions(userGateway, messagingGateway);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotTheChef() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getChefId()).thenReturn(99L);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsReady(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.USER_IS_NOT_THE_CHEF, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getChefId();
        verifyNoInteractions(userGateway, messagingGateway);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotInPreparation() {
        // Given
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getChefId()).thenReturn(employeeId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsReady(orderId, employeeId)
        );

        // Then
        assertEquals(DomainError.ORDER_CANNOT_BE_READY, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getChefId();
        verify(order).getStatus();
        verifyNoInteractions(userGateway, messagingGateway);
        verify(orderRepository, never()).save(any());
    }


    @Test
    void shouldMarkOrderAsDeliveredSuccessfully() {
        // Given
        String pin = "123456";
        Long clientId = 40L;
        BasicUserData clientData = mock(BasicUserData.class);
        BasicUserData employeeData = mock(BasicUserData.class);
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getId()).thenReturn(orderId);
        when(order.getClientId()).thenReturn(clientId);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.READY.getName());
        when(order.getPin()).thenReturn(pin);
        when(userGateway.getClientData(clientId)).thenReturn(clientData);
        when(clientData.getEmail()).thenReturn("cliente@email.com");
        when(userGateway.getClientLoggedData()).thenReturn(employeeData);
        when(employeeData.getEmail()).thenReturn("empleado@email.com");

        // When
        assertDoesNotThrow(() ->
                orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        ArgumentCaptor<CreateTraceability> traceabilityCaptor =
                ArgumentCaptor.forClass(CreateTraceability.class);

        verify(order).setStatus(OrderStatusEnum.DELIVERED.getName());
        verify(orderRepository).save(order);
        verify(traceabilityGateway).createTraceability(traceabilityCaptor.capture());
        CreateTraceability traceability = traceabilityCaptor.getValue();
        assertEquals(orderId, traceability.getOrderId());
        assertEquals(clientId, traceability.getClientId());
        assertEquals("cliente@email.com", traceability.getClientEmail());
        assertEquals(employeeId, traceability.getEmployeeId());
        assertEquals("empleado@email.com", traceability.getEmployeeEmail());
        assertEquals(OrderStatusEnum.READY.getName(), traceability.getPreviousStatus());
        assertEquals(OrderStatusEnum.DELIVERED.getName(), traceability.getNewStatus());
        verify(userGateway).getClientData(clientId);
        verify(userGateway).getClientLoggedData();
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsNotAssociatedWhileMarkingOrderAsDelivered() {
        // Given
        String pin = "123456";
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        assertEquals(DomainError.UNRELATED_EMPLOYEE, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExistWhileMarkingOrderAsDelivered() {
        // Given
        String pin = "123456";
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(orderRepository.findById(orderId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        assertEquals(DomainError.ORDER_NOT_FOUND, exception.getError());
        verify(employeeRestaurantRepository).findByEmployeeId(employeeId);
        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderBelongsToAnotherRestaurantWhileMarkingAsDelivered() {
        // Given
        String pin = "123456";
        Long anotherRestaurantId = 99L;
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(anotherRestaurantId);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        assertEquals(DomainError.USER_CANNOT_UPDATE_ORDER, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getRestaurantId();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotReadyWhileMarkingAsDelivered() {
        // Given
        String pin = "123456";
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.IN_PREPARATION.getName());

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        assertEquals(DomainError.ORDER_CANNOT_BE_DELIVERED, exception.getError());
        verify(order).getStatus();
        verify(order, never()).getPin();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPinIsInvalidWhileMarkingAsDelivered() {
        // Given
        String correctPin = "123456";
        String incorrectPin = "999999";
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.READY.getName());
        when(order.getPin()).thenReturn(correctPin);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, incorrectPin)
        );

        // Then
        assertEquals(DomainError.INVALID_PIN, exception.getError());
        verify(order).getPin();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderHasNoPinWhileMarkingAsDelivered() {
        // Given
        String pin = "123456";
        when(employeeRestaurantRepository.findByEmployeeId(employeeId)).thenReturn(employeeRestaurant);
        when(employeeRestaurant.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getRestaurantId()).thenReturn(employeeRestaurantId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.READY.getName());
        when(order.getPin()).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.markAsDelivered(orderId, employeeId, pin)
        );

        // Then
        assertEquals(DomainError.INVALID_PIN, exception.getError());
        verify(order).getPin();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldCancelOrderSuccessfully() {
        // Given
        BasicUserData clientData = mock(BasicUserData.class);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getId()).thenReturn(orderId);
        when(order.getClientId()).thenReturn(userLoggedId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.PENDING.getName());
        when(userGateway.getClientData(userLoggedId)).thenReturn(clientData);
        when(clientData.getEmail()).thenReturn("cliente@email.com");

        // When
        assertDoesNotThrow(() ->
                orderUseCase.cancelOrder(orderId, userLoggedId)
        );

        // Then
        ArgumentCaptor<CreateTraceability> traceabilityCaptor =
                ArgumentCaptor.forClass(CreateTraceability.class);

        verify(order).setStatus(OrderStatusEnum.CANCELLED.getName());
        verify(orderRepository).save(order);
        verify(traceabilityGateway).createTraceability(traceabilityCaptor.capture());
        CreateTraceability traceability = traceabilityCaptor.getValue();
        assertEquals(orderId, traceability.getOrderId());
        assertEquals(userLoggedId, traceability.getClientId());
        assertEquals("cliente@email.com", traceability.getClientEmail());
        assertEquals(OrderStatusEnum.PENDING.getName(), traceability.getPreviousStatus());
        assertEquals(OrderStatusEnum.CANCELLED.getName(), traceability.getNewStatus());
        verify(userGateway).getClientData(userLoggedId);
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExistWhileCanceling() {
        // Given
        when(orderRepository.findById(orderId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.cancelOrder(orderId, userLoggedId)
        );

        // Then
        assertEquals(DomainError.ORDER_NOT_FOUND, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenClientTriesToCancelAnotherClientOrder() {
        // Given
        Long anotherClientId = 99L;
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getClientId()).thenReturn(anotherClientId);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.cancelOrder(orderId, userLoggedId)
        );

        // Then
        assertEquals(DomainError.INVALID_CLIENT, exception.getError());
        verify(orderRepository).findById(orderId);
        verify(order).getClientId();
        verify(order, never()).getStatus();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldNotifyClientAndThrowExceptionWhenOrderIsNotPendingWhileCanceling() {
        // Given
        String cellphone = "3001234567";
        BasicUserData basicUserData = mock(BasicUserData.class);
        when(orderRepository.findById(orderId)).thenReturn(order);
        when(order.getClientId()).thenReturn(userLoggedId);
        when(order.getStatus()).thenReturn(OrderStatusEnum.IN_PREPARATION.getName());
        when(userGateway.getClientLoggedData()).thenReturn(basicUserData);
        when(basicUserData.getCellphone()).thenReturn(cellphone);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.cancelOrder(orderId, userLoggedId)
        );

        // Then
        assertEquals(DomainError.ORDER_CANNOT_BE_CANCEL, exception.getError());
        ArgumentCaptor<MessageModel> messageCaptor = ArgumentCaptor.forClass(MessageModel.class);
        verify(messagingGateway).sendMessage(messageCaptor.capture());
        MessageModel sentMessage = messageCaptor.getValue();
        assertEquals(cellphone, sentMessage.getCellphone());
        assertEquals(
                "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse",
                sentMessage.getMessage()
        );
        verify(userGateway).getClientLoggedData();
        verify(order).getStatus();
        verify(order, never()).setStatus(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldFindDeliveredOrdersByOwner() {
        // Given
        Long ownerId = 1L;
        Long restaurantId = 10L;
        Restaurant restaurant = Restaurant.builder()
                .id(restaurantId)
                .build();
        List<OrderEmployee> expectedOrders = List.of(
                OrderEmployee.builder()
                        .orderId(100L)
                        .employeeId(20L)
                        .build(),
                OrderEmployee.builder()
                        .orderId(101L)
                        .employeeId(21L)
                        .build()
        );
        when(restaurantRepository.findByOwnerId(ownerId)).thenReturn(restaurant);
        when(orderRepository.findOrdersByRestaurantIdAndStatus(restaurantId, OrderStatusEnum.DELIVERED.getName())).thenReturn(expectedOrders);

        // When
        List<OrderEmployee> result =
                orderUseCase.findOrderEmployeeByOwner(ownerId);

        // Then
        assertEquals(expectedOrders, result);
        verify(restaurantRepository).findByOwnerId(ownerId);
        verify(orderRepository).findOrdersByRestaurantIdAndStatus(restaurantId, OrderStatusEnum.DELIVERED.getName());
    }

    @Test
    void shouldThrowExceptionWhenOwnerHasNoRestaurant() {
        // Given
        Long ownerId = 1L;
        when(restaurantRepository.findByOwnerId(ownerId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderUseCase.findOrderEmployeeByOwner(ownerId)
        );

        // Then
        assertEquals(DomainError.USER_HAS_NOT_RESTAURANT, exception.getError());
        verify(restaurantRepository).findByOwnerId(ownerId);
        verifyNoInteractions(orderRepository);
    }
}
