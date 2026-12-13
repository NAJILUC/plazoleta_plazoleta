package com.pragma.plazoleta.model.restaurant.gateways;

import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;

public interface RestaurantRepository {

    Restaurant save(Restaurant restaurant);

    Restaurant findByOwnerId(Long ownerId);

    PageResult<Restaurant> findAll(int page, int size, String search, String orderBy, String order);

    Restaurant findById(Long id);
}
