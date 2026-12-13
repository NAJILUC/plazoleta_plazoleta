package com.pragma.plazoleta.usecase.employeerestaurantcase;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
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
class EmployeeRestaurantUseCaseTest {

    @Mock
    private EmployeeRestaurantRepository employeeRestaurantRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private EmployeeRestaurantUseCase employeeRestaurantUseCase;

    private EmployeeRestaurant employeeRestaurant;
    private Long ownerId;
    Restaurant restaurant;

    @BeforeEach
    void setup() {
        employeeRestaurant = EmployeeRestaurant.builder()
                .employeeId(2L)
                .build();
        ownerId = 1L;
        restaurant = Restaurant.builder()
                .id(10L)
                .build();
    }

    @Test
    void shouldSaveEmployeeRestaurantSuccessfully() {
        // Given
        when(restaurantRepository.findByOwnerId(ownerId)).thenReturn(restaurant);
        when(employeeRestaurantRepository.save(any(EmployeeRestaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        employeeRestaurantUseCase.saveEmployeeRestaurant(employeeRestaurant, ownerId);

        // Then
        assertEquals(10L, employeeRestaurant.getRestaurantId());
        verify(restaurantRepository).findByOwnerId(ownerId);
        verify(employeeRestaurantRepository).save(employeeRestaurant);

    }

    @Test
    void shouldThrowExceptionWhenRestaurantByOwnerDoesNotExist() {
        // Given
        when(restaurantRepository.findByOwnerId(ownerId)).thenReturn(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> employeeRestaurantUseCase.saveEmployeeRestaurant(employeeRestaurant, ownerId)
        );

        assertEquals(DomainError.RESTAURANT_NOT_FOUND, exception.getError());
        verify(restaurantRepository).findByOwnerId(ownerId);
        verify(employeeRestaurantRepository, never()).save(any(EmployeeRestaurant.class));
    }

}