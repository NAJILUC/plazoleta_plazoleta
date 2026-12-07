package com.pragma.plazoleta.usecase.dish;

import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exceptions.CategoryNotFoundException;
import com.pragma.plazoleta.model.exceptions.RestaurantNotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DishUseCase {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish saveDish(Dish dish, Long ownerId) {
        Category category = categoryRepository.findById(dish.getCategory().getId());
        if (category == null) {
            throw new CategoryNotFoundException("Category not found");
        }
        Restaurant restaurant = validateRestaurantDish(ownerId);
        dish.setCategory(category);
        dish.setRestaurantId(restaurant.getId());
        dish.setActive(true);
        return dishRepository.save(dish);
    }

    private Restaurant validateRestaurantDish(Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId);
        if (restaurant == null) {
            throw new RestaurantNotFoundException("Restaurant by owner not found");
        }
        return restaurant;
    }
}
