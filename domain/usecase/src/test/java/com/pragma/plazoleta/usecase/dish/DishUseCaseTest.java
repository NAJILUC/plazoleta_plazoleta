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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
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
                DomainException.class,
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
                DomainException.class,
                () -> dishUseCase.saveDish(dish, 1L)
        );

        verify(categoryRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldUpdateDishSuccessfully() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .name("Dish Test")
                .description("Old description")
                .price(10L)
                .restaurantId(1L)
                .active(true)
                .build();

        Dish updateData = Dish.builder()
                .description("New description")
                .price(20L)
                .build();

        restaurant.setId(1L);

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);

        // When
        dishUseCase.updateDish(updateData, 1L, 1L);

        // Then
        assertEquals("New description", existingDish.getDescription());
        assertEquals(20L, existingDish.getPrice());
        assertEquals("Dish Test", existingDish.getName());
        assertEquals(1L, existingDish.getRestaurantId());

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository).save(existingDish);
    }

    @Test
    void shouldThrowExceptionWhenDishDoesNotExist() {
        // Given
        when(dishRepository.findById(1L)).thenReturn(null);

        // When & Then
        assertThrows(
                DomainException.class,
                () -> dishUseCase.updateDish(dish, 1L, 1L)
        );

        verify(dishRepository).findById(1L);
        verify(restaurantRepository, never()).findByOwnerId(any(Long.class));
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowExceptionWhenRestaurantDoesNotExist() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .restaurantId(1L)
                .build();

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(null);

        // When & Then
        assertThrows(
                DomainException.class,
                () -> dishUseCase.updateDish(dish, 1L, 1L)
        );

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowExceptionWhenDishDoesNotBelongToRestaurant() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .restaurantId(2L)
                .build();

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);

        // When & Then
        assertThrows(
                DomainException.class,
                () -> dishUseCase.updateDish(dish, 1L, 1L)
        );

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldDeactivateActiveDishSuccessfully() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .name("Dish Test")
                .description("Old description")
                .price(10L)
                .restaurantId(1L)
                .active(true)
                .build();

        restaurant.setId(1L);

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);

        // When
        dishUseCase.changeDishStatus(1L, 1L);

        // Then
        assertFalse(existingDish.getActive());

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository).save(existingDish);
    }

    @Test
    void shouldActivateInactiveDishSuccessfully() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .name("Dish Test")
                .description("Old description")
                .price(10L)
                .restaurantId(1L)
                .active(false)
                .build();

        restaurant.setId(1L);

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);

        // When
        dishUseCase.changeDishStatus(1L, 1L);

        // Then
        assertTrue(existingDish.getActive());

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository).save(existingDish);
    }

    @Test
    void shouldThrowExceptionWhenDishDoesNotBelongToRestaurantForStatusChange() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .restaurantId(2L)
                .build();

        restaurant.setId(1L);

        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurant);
        when(dishRepository.findById(1L)).thenReturn(existingDish);

        // When & Then
        assertThrows(
                DomainException.class,
                () -> dishUseCase.changeDishStatus(1L, 1L)
        );

        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository).findById(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowExceptionWhenRestaurantDoesNotExistForStatusChange() {
        // Given
        Dish existingDish = Dish.builder()
                .id(1L)
                .restaurantId(1L)
                .active(true)
                .build();

        when(dishRepository.findById(1L)).thenReturn(existingDish);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> dishUseCase.changeDishStatus(1L, 1L)
        );

        assertEquals(DomainError.RESTAURANT_NOT_FOUND, exception.getError());

        verify(dishRepository).findById(1L);
        verify(restaurantRepository).findByOwnerId(1L);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowExceptionWhenDishDoesNotExistForStatusChange() {
        // Given
        when(dishRepository.findById(1L)).thenReturn(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> dishUseCase.changeDishStatus(1L, 1L)
        );

        assertEquals(DomainError.DISH_NOT_FOUND, exception.getError());

        verify(dishRepository).findById(1L);
        verify(restaurantRepository, never()).findByOwnerId(any(Long.class));
        verify(dishRepository, never()).save(any(Dish.class));
    }

    //HERE

    @Test
    void shouldFindAllActiveDishesByRestaurantSuccessfully() {
        // Given
        int page = 0;
        int size = 10;
        String orderBy = "name";
        String order = "ASC";
        Long restaurantId = 1L;

        restaurant.setId(restaurantId);

        PageResult<Dish> expectedResult = new PageResult<>(
                List.of(dish),
                page,
                size,
                1L,
                1
        );

        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(dishRepository.findAllActives(page, size, orderBy, order, restaurantId, null)).thenReturn(expectedResult);

        // When
        PageResult<Dish> result = dishUseCase.findAllActives(page, size, orderBy, order, restaurantId, null);

        // Then
        assertEquals(expectedResult, result);
        verify(restaurantRepository).findById(restaurantId);
        verify(categoryRepository, never()).findById(any(Long.class));
        verify(dishRepository).findAllActives(page, size, orderBy, order, restaurantId, null);
    }

    @Test
    void shouldFindAllActiveDishesByRestaurantAndCategorySuccessfully() {
        // Given
        int page = 0;
        int size = 10;
        String orderBy = "name";
        String order = "ASC";
        Long restaurantId = 1L;
        Long categoryId = 1L;

        restaurant.setId(restaurantId);

        PageResult<Dish> expectedResult = new PageResult<>(
                List.of(dish),
                page,
                size,
                1L,
                1
        );

        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(categoryRepository.findById(categoryId)).thenReturn(category);
        when(dishRepository.findAllActives(page, size, orderBy, order, restaurantId, categoryId)).thenReturn(expectedResult);

        // When
        PageResult<Dish> result = dishUseCase.findAllActives(
                page, size, orderBy, order, restaurantId, categoryId
        );

        // Then
        assertEquals(expectedResult, result);

        verify(restaurantRepository).findById(restaurantId);
        verify(categoryRepository).findById(categoryId);
        verify(dishRepository).findAllActives(page, size, orderBy, order, restaurantId, categoryId);
    }

    @Test
    void shouldThrowExceptionWhenRestaurantDoesNotExistForDishListing() {
        // Given
        Long restaurantId = 1L;

        when(restaurantRepository.findById(restaurantId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> dishUseCase.findAllActives(
                        0, 10, "name", "ASC", restaurantId, null
                )
        );

        // Then
        assertEquals(DomainError.RESTAURANT_NOT_FOUND, exception.getError());

        verify(restaurantRepository).findById(restaurantId);
        verifyNoInteractions(categoryRepository);
        verifyNoInteractions(dishRepository);
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExistForDishListing() {
        // Given
        Long restaurantId = 1L;
        Long categoryId = 1L;

        when(restaurantRepository.findById(restaurantId)).thenReturn(restaurant);
        when(categoryRepository.findById(categoryId)).thenReturn(null);

        // When
        DomainException exception = assertThrows(
                DomainException.class,
                () -> dishUseCase.findAllActives(
                        0, 10, "name", "ASC", restaurantId, categoryId
                )
        );

        // Then
        assertEquals(DomainError.CATEGORY_NOT_FOUND, exception.getError());

        verify(restaurantRepository).findById(restaurantId);
        verify(categoryRepository).findById(categoryId);
        verifyNoInteractions(dishRepository);
    }

}