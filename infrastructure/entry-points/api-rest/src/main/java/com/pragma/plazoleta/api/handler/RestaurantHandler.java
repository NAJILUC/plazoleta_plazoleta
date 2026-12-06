package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.response.common.RestaurantResponse;
import com.pragma.plazoleta.api.mapper.request.RestaurantRequestMapper;
import com.pragma.plazoleta.api.mapper.response.RestaurantResponseMapper;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.usecase.restaurant.RestaurantUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantHandler {

    private final RestaurantUseCase restaurantUseCase;
    private final RestaurantResponseMapper restaurantResponseMapper;
    private final RestaurantRequestMapper restaurantRequestMapper;

    public RestaurantResponse saveRestaurant(CreateRestaurantRequest createRestaurantRequest) {
        Restaurant restaurant = restaurantRequestMapper.toRestaurant(createRestaurantRequest);
        return restaurantResponseMapper.toRestaurantResponse(restaurantUseCase.saveRestaurant(restaurant));
    }
}
