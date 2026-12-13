package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantListResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantResponse;
import com.pragma.plazoleta.api.dto.response.common.PageResponse;
import com.pragma.plazoleta.api.mapper.request.RestaurantRequestMapper;
import com.pragma.plazoleta.api.mapper.response.DishResponseMapper;
import com.pragma.plazoleta.api.mapper.response.RestaurantResponseMapper;
import com.pragma.plazoleta.api.mapper.response.common.PageResponseMapper;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.usecase.dish.DishUseCase;
import com.pragma.plazoleta.usecase.restaurant.RestaurantUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantHandler {

    private final RestaurantUseCase restaurantUseCase;
    private final RestaurantResponseMapper restaurantResponseMapper;
    private final RestaurantRequestMapper restaurantRequestMapper;
    private final DishUseCase dishUseCase;
    private final DishResponseMapper dishResponseMapper;

    public RestaurantResponse saveRestaurant(CreateRestaurantRequest createRestaurantRequest) {
        Restaurant restaurant = restaurantRequestMapper.toRestaurant(createRestaurantRequest);
        return restaurantResponseMapper.toRestaurantResponse(restaurantUseCase.saveRestaurant(restaurant));
    }

    public PageResponse<RestaurantListResponse> findAll(int page, int size, String search, String orderBy, String order) {
        PageResult<Restaurant> restaurants = restaurantUseCase.findAll(page, size, search, orderBy, order);
        return PageResponseMapper.toResponse(restaurants, restaurantResponseMapper::toListResponse);
    }

    public PageResponse<DishResponse> getAllActives(int page, int size, String orderBy, String order, Long restaurantId, Long categoryId) {
        PageResult<Dish> dishes = dishUseCase.findAllActives(page, size, orderBy, order, restaurantId, categoryId);
        return PageResponseMapper.toResponse(dishes, dishResponseMapper::toDishResponse);
    }
}
