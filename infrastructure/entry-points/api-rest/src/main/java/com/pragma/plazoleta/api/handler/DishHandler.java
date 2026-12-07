package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateDishRequest;
import com.pragma.plazoleta.api.dto.request.UpdateDishRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.mapper.request.DishRequestMapper;
import com.pragma.plazoleta.api.mapper.response.DishResponseMapper;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.usecase.dish.DishUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DishHandler {

    private final DishUseCase dishUseCase;
    private final DishRequestMapper dishRequestMapper;
    private final DishResponseMapper dishResponseMapper;

    public DishResponse saveDish(CreateDishRequest createDishRequest) {
        Dish dish = dishRequestMapper.toDish(createDishRequest);
        return dishResponseMapper.toDishResponse(dishUseCase.saveDish(dish, createDishRequest.getOwnerId()));
    }

    public void updateDish(UpdateDishRequest updateDishRequest, Long dishId){
        Dish dish = dishRequestMapper.toDish(updateDishRequest);
        dishUseCase.updateDish(dish, updateDishRequest.getOwnerId(), dishId);
    }
}
