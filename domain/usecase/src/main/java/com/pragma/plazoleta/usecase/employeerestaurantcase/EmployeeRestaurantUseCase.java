package com.pragma.plazoleta.usecase.employeerestaurantcase;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmployeeRestaurantUseCase {

    private final EmployeeRestaurantRepository employeeRestaurantRepository;
    private final RestaurantRepository restaurantRepository;

    public void saveEmployeeRestaurant(EmployeeRestaurant employeeRestaurant, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId);
        if (restaurant == null) {
            throw new DomainException(DomainError.RESTAURANT_NOT_FOUND);
        }
        employeeRestaurant.setRestaurantId(restaurant.getId());
        employeeRestaurantRepository.save(employeeRestaurant);
    }
}
