package com.pragma.plazoleta.model.employeerestaurant.gateways;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;

public interface EmployeeRestaurantRepository {

    EmployeeRestaurant save(EmployeeRestaurant employeeRestaurant);

    EmployeeRestaurant findByEmployeeId(Long id);
}
