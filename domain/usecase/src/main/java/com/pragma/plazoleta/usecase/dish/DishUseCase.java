package com.pragma.plazoleta.usecase.dish;

import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.pagination.PageResult;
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
            throw new DomainException(DomainError.CATEGORY_NOT_FOUND);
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
            throw new DomainException(DomainError.RESTAURANT_NOT_FOUND);
        }
        return restaurant;
    }

    public void updateDish(Dish dish, Long ownerId, Long dishId) {
        Dish existingDish = dishRepository.findById(dishId);
        if (existingDish == null) {
            throw new DomainException(DomainError.DISH_NOT_FOUND);
        }
        Restaurant restaurant = validateRestaurantDish(ownerId);

        if (!existingDish.getRestaurantId().equals(restaurant.getId())) {
            throw new DomainException(DomainError.DISH_NOT_FROM_RESTAURANT);
        }

        if (dish.getDescription() != null && !dish.getDescription().isBlank()) {
            existingDish.setDescription(dish.getDescription());
        }

        if (dish.getPrice() != null) {
            existingDish.setPrice(dish.getPrice());
        }
        dishRepository.save(existingDish);
    }

    public void changeDishStatus(Long ownerId, Long dishId) {
        Dish dish = dishRepository.findById(dishId);
        if (dish == null) {
            throw new DomainException(DomainError.DISH_NOT_FOUND);
        }
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId);
        if (restaurant == null) {
            throw new DomainException(DomainError.RESTAURANT_NOT_FOUND);
        }
        if (!dish.getRestaurantId().equals(restaurant.getId())) {
            throw new DomainException(DomainError.DISH_NOT_FROM_RESTAURANT);
        }
        dish.setActive(!dish.getActive());
        dishRepository.save(dish);
    }

    public PageResult<Dish> findAllActives(int page, int size, String orderBy, String order, Long restaurantId, Long categoryId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId);
        if (restaurant == null) {
            throw new DomainException(DomainError.RESTAURANT_NOT_FOUND);
        }
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId);
            if (category == null) {
                throw new DomainException(DomainError.CATEGORY_NOT_FOUND);
            }
        }
        return dishRepository.findAllActives(page, size, orderBy, order, restaurantId, categoryId);
    }
}
