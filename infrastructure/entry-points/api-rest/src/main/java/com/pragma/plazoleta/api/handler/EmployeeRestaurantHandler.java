package com.pragma.plazoleta.api.handler;

import com.pragma.plazoleta.api.dto.request.CreateEmployeeRestaurantRequest;
import com.pragma.plazoleta.api.mapper.request.EmployeeRestaurantRequestMapper;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.usecase.employeerestaurantcase.EmployeeRestaurantUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeRestaurantHandler {

    private final EmployeeRestaurantUseCase employeeRestaurantUseCase;
    private final EmployeeRestaurantRequestMapper employeeRestaurantRequestMapper;

    public void saveEmployeeRestaurant(Long userLoggedId, CreateEmployeeRestaurantRequest createEmployeeRestaurantRequest) {
        EmployeeRestaurant employeeRestaurant = employeeRestaurantRequestMapper.toEmployeeRestaurant(createEmployeeRestaurantRequest);
        employeeRestaurantUseCase.saveEmployeeRestaurant(employeeRestaurant, userLoggedId);
    }
}
