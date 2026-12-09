package com.pragma.plazoleta.api.mapper.request;

import com.pragma.plazoleta.api.dto.request.CreateEmployeeRestaurantRequest;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface EmployeeRestaurantRequestMapper {

    EmployeeRestaurant toEmployeeRestaurant(CreateEmployeeRestaurantRequest createEmployeeRestaurantRequest);
}
