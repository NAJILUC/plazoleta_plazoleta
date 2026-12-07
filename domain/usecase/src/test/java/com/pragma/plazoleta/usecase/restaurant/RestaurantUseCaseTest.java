package com.pragma.plazoleta.usecase.restaurant;

import com.pragma.plazoleta.model.exceptions.UserIsNotOwnerException;
import com.pragma.plazoleta.model.exceptions.UserNotFoundException;
import com.pragma.plazoleta.model.exceptions.UserServiceUnavailableException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void setup(){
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
        doThrow(new UserNotFoundException("User not found"))
                .when(userGateway).validateOwner(999L);

        // When & Then
        assertThrows(
                UserNotFoundException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotOwner() {
        // Given
        doThrow(new UserIsNotOwnerException("User is not owner"))
                .when(userGateway).validateOwner(1L);

        // When & Then
        assertThrows(
                UserIsNotOwnerException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void shouldThrowExceptionWhenUserServiceIsUnavailable() {
        // Given
        doThrow(new UserServiceUnavailableException("User service unavailable"))
                .when(userGateway).validateOwner(1L);

        // When & Then
        assertThrows(
                UserServiceUnavailableException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

}