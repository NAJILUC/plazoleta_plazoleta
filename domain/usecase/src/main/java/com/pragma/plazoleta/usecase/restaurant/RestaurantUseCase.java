package com.pragma.plazoleta.usecase.restaurant;

import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public class RestaurantUseCase {

    private final RestaurantRepository restaurantRepository;
    private final UserGateway userGateway;

    public Restaurant saveRestaurant(Restaurant restaurant) {
        userGateway.validateOwner(restaurant.getOwnerId());
        return restaurantRepository.save(restaurant);
    }
}
