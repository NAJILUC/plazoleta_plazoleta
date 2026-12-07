package com.pragma.plazoleta.usecase.dish;

import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exceptions.CategoryNotFoundException;
import com.pragma.plazoleta.model.exceptions.RestaurantNotFoundException;
import com.pragma.plazoleta.model.exceptions.UserNotOwnerException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
public class DishUseCase {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish saveDish(Dish dish, Long ownerId) {
        if (categoryRepository.findById(dish.getCategory().getId()) == null) {
            throw new CategoryNotFoundException("Category not found");
        }
        validateRestaurantDish(dish, ownerId);
        return dishRepository.save(dish);
    }

    private void validateRestaurantDish(Dish dish, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(dish.getRestaurantId());
        if (restaurant == null) {
            throw new RestaurantNotFoundException("Restaurant not found");
        }
        if (!Objects.equals(restaurant.getOwnerId(), ownerId)) {
            throw new UserNotOwnerException("Dish owner does not match restaurant owner");
        }
    }
}
