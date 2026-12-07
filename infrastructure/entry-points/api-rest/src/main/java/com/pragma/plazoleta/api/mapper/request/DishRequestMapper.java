package com.pragma.plazoleta.api.mapper.request;

import com.pragma.plazoleta.api.dto.request.CreateDishRequest;
import com.pragma.plazoleta.api.dto.request.UpdateDishRequest;
import com.pragma.plazoleta.model.dish.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface DishRequestMapper {

    @Mapping(target = "category.id", source = "categoryId")
    Dish toDish(CreateDishRequest createDishRequest);

    Dish toDish(UpdateDishRequest updateDishRequest);
}
