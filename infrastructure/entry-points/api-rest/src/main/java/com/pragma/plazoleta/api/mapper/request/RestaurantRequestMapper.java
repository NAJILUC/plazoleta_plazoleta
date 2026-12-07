package com.pragma.plazoleta.api.mapper.request;

import com.pragma.plazoleta.api.dto.request.CreateRestaurantRequest;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface RestaurantRequestMapper {

    Restaurant toRestaurant(CreateRestaurantRequest createRestaurantRequest);
}
