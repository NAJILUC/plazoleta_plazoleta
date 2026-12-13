package com.pragma.plazoleta.model.dish.gateways;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.pagination.PageResult;

public interface DishRepository {

    Dish save(Dish dish);

    Dish findById(Long id);

    PageResult<Dish> findAllActives(int page, int size, String orderBy, String order, Long restaurantId, Long categoryId);
}
