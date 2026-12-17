package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateDishRequest;
import com.pragma.plazoleta.api.dto.request.UpdateDishRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.mapper.request.DishRequestMapper;
import com.pragma.plazoleta.api.mapper.response.DishResponseMapper;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.usecase.dish.DishUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.logging.LoggersEndpoint;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DishHandler {

    private final DishUseCase dishUseCase;
    private final DishRequestMapper dishRequestMapper;
    private final DishResponseMapper dishResponseMapper;
    private final LoggersEndpoint loggersEndpoint;

    public DishResponse saveDish(Long userLoggedId, CreateDishRequest createDishRequest) {
        Dish dish = dishRequestMapper.toDish(createDishRequest);
        return dishResponseMapper.toDishResponse(dishUseCase.saveDish(dish, userLoggedId));
    }

    public void updateDish(Long userLoggedId, UpdateDishRequest updateDishRequest, Long dishId) {
        Dish dish = dishRequestMapper.toDish(updateDishRequest);
        dishUseCase.updateDish(dish, userLoggedId, dishId);
    }

    public void changeDishStatus(Long userLoggedId, Long dishId) {
        dishUseCase.changeDishStatus(userLoggedId, dishId);
    }
}
