package com.pragma.plazoleta.usecase.dish;

import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exceptions.*;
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

    public void updateDish(Dish dish, Long ownerId, Long dishId) {
        Dish existingDish = dishRepository.findById(dishId);
        if (existingDish == null) {
            throw new DishNotFoundException("Dish not found");
        }
        Restaurant restaurant = validateRestaurantDish(ownerId);

        if(!existingDish.getRestaurantId().equals(restaurant.getId())) {
            throw new DishFromRestaurantNotFoundException("Dish not found for this restaurant");
        }

        if(dish.getDescription()!=null && !dish.getDescription().isBlank()){
            existingDish.setDescription(dish.getDescription());
        }

        if(dish.getPrice()!= null){
            existingDish.setPrice(dish.getPrice());
        }
        dishRepository.save(existingDish);
    }

    public void changeDishStatus(Long ownerId, Long dishId) {
        Dish dish = dishRepository.findById(dishId);
        if (dish == null) {
            throw new DishNotFoundException("Dish not found");
        }
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId);
        if (restaurant == null) {
            throw new RestaurantNotFoundException("Restaurant by owner not found");
        }
        if(!dish.getRestaurantId().equals(restaurant.getId())){
            throw new DishFromRestaurantNotFoundException("Dish not from this owner restaurant");
        }
        dish.setActive(!dish.getActive());
        dishRepository.save(dish);
    }
}
