package com.pragma.plazoleta.usecase.restaurant;

import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public class RestaurantUseCase {

    private final RestaurantRepository restaurantRepository;

    public Restaurant saveRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }
}
