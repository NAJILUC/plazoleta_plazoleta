package com.pragma.plazoleta.model.employeerestaurant;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class EmployeeRestaurant {

    private Long id;
    private Long employeeId;
    private Long restaurantId;
}
