package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.EmployeeRestaurantEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.Optional;

public interface EmployeeRestaurantJPARepository extends CrudRepository<EmployeeRestaurantEntity, Long>, QueryByExampleExecutor<EmployeeRestaurantEntity> {

    Optional<EmployeeRestaurantEntity> findByEmployeeId(Long employeeId);
}
