package com.pragma.plazoleta.usecase.employeerestaurantcase;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exceptions.RestaurantNotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmployeeRestaurantUseCase {

    private final EmployeeRestaurantRepository employeeRestaurantRepository;
    private final RestaurantRepository restaurantRepository;

    public void saveEmployeeRestaurant(EmployeeRestaurant employeeRestaurant, Long ownerId){
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId);
        if (restaurant == null) {
            throw new RestaurantNotFoundException("Restaurant by owner not found");
        }
        employeeRestaurant.setRestaurantId(restaurant.getId());
        employeeRestaurantRepository.save(employeeRestaurant);
    }
}
