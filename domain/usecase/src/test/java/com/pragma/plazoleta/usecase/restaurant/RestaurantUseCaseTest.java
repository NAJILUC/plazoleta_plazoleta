package com.pragma.plazoleta.usecase.restaurant;

import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationError;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private UserGateway userGateway;

    @InjectMocks
    private RestaurantUseCase restaurantUseCase;

    private Restaurant restaurant;

    @BeforeEach
    void setup() {
        restaurant = Restaurant.builder()
                .name("Restaurant Test")
                .address("Address Test")
                .ownerId(1L)
                .cellphone("123456789")
                .urlLogo("https://example.com/logo.png")
                .nit("1234567890")
                .build();
    }

    @Test
    void shouldSaveRestaurantSuccessfully() {
        // Given
        when(restaurantRepository.save(any(Restaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Restaurant savedRestaurant = restaurantUseCase.saveRestaurant(restaurant);

        // Then
        assertEquals(restaurant, savedRestaurant);
        verify(userGateway).validateOwner(1L);
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        // Given
        restaurant.setOwnerId(999L);
        doThrow(new DomainException(DomainError.USER_NOT_FOUND))
                .when(userGateway).validateOwner(999L);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertEquals(DomainError.USER_NOT_FOUND, exception.getError());
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotOwner() {
        // Given
        doThrow(new DomainException(DomainError.USER_IS_NOT_OWNER))
                .when(userGateway).validateOwner(1L);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertEquals(DomainError.USER_IS_NOT_OWNER, exception.getError());
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void shouldThrowExceptionWhenUserServiceIsUnavailable() {
        // Given
        doThrow(new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE))
                .when(userGateway).validateOwner(1L);

        // When & Then
        UserIntegrationException exception = assertThrows(
                UserIntegrationException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );
        assertEquals(UserIntegrationError.USER_SERVICE_UNAVAILABLE, exception.getError());
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void shouldFindAllRestaurantsSuccessfully() {
        // Given
        int page = 0;
        int size = 10;
        String search = null;
        String orderBy = "name";
        String order = "ASC";

        PageResult<Restaurant> expectedResult = new PageResult<>(List.of(restaurant), page, size, 1L, 1);

        when(restaurantRepository.findAll(page, size, search, orderBy, order))
                .thenReturn(expectedResult);

        // When
        PageResult<Restaurant> result = restaurantUseCase.findAll(page, size, search, orderBy, order);

        // Then
        assertEquals(expectedResult, result);

        verify(restaurantRepository).findAll(page, size, search, orderBy, order);
        verifyNoMoreInteractions(restaurantRepository);
        verifyNoInteractions(userGateway);
    }
}