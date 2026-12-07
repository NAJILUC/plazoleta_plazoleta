package com.pragma.plazoleta.usecase.dish;

import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exceptions.CategoryNotFoundException;
import com.pragma.plazoleta.model.exceptions.RestaurantNotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    @Mock
    private DishRepository dishRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private DishUseCase dishUseCase;

    private Dish dish;
    private Category category;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Category Test")
                .description("Description Test")
                .build();

        dish = Dish.builder()
                .name("Dish Test")
                .category(category)
                .description("Description Test")
                .price(10L)
                .urlImage("https://example.com/image.png")
                .build();

        restaurant = Restaurant.builder()
                .name("Restaurant Test")
                .address("Address Test")
                .ownerId(1L)
                .cellphone("123456789")
                .urlLogo("https://example.com/logo.png")
                .nit("1234567890")
                .build();
    }

    @Test
    void shouldSaveDishSuccessfully() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(category);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);
        when(dishRepository.save(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Dish savedDish = dishUseCase.saveDish(dish, 1L);

        // Then
        assertEquals(dish, savedDish);
        assertEquals(restaurant.getId(), savedDish.getRestaurantId());
        assertEquals(true, savedDish.getActive());
        verify(categoryRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository).save(dish);
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(null);

        // When & Then
        assertThrows(
                CategoryNotFoundException.class,
                () -> dishUseCase.saveDish(dish, 1L)
        );

        verify(categoryRepository).findById(1L);
        verify(restaurantRepository, never()).findByOwnerId(any(Long.class));
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowExceptionWhenRestaurantByOwnerDoesNotExist() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(category);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(null);

        // When & Then
        assertThrows(
                RestaurantNotFoundException.class,
                () -> dishUseCase.saveDish(dish, 1L)
        );

        verify(categoryRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }
}