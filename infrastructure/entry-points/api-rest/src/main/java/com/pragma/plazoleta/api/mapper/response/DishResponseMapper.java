package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.dto.response.common.BasicIdNameResponse;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.dish.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface DishResponseMapper {

    @Mapping(target = "price", expression = "java(formatPrice(dish.getPrice()))")
    DishResponse toDishResponse(Dish dish);

    BasicIdNameResponse toBasicIdNameResponse(Category category);

    default String formatPrice(Long price) {
        if (price == null) {
            return "-";
        }
        return "$" + String.format("%,d", price).replace(",", ".");
    }
}

