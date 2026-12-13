package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.RestaurantListResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantResponse;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface RestaurantResponseMapper {

    RestaurantResponse toRestaurantResponse(Restaurant restaurant);

    RestaurantListResponse toListResponse(Restaurant restaurant);
}
