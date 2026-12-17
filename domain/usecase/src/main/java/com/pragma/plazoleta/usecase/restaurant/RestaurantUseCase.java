package com.pragma.plazoleta.usecase.restaurant;

import com.pragma.plazoleta.model.pagination.PageResult;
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

    public PageResult<Restaurant> findAll(int page, int size, String search, String orderBy, String order) {
        return restaurantRepository.findAll(page, size, search, orderBy, order);
    }
}
