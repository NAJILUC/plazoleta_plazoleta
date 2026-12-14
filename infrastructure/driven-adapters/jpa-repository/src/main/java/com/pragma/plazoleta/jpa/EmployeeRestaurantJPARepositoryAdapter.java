package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.EmployeeRestaurantEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeRestaurantJPARepositoryAdapter extends AdapterOperations<EmployeeRestaurant, EmployeeRestaurantEntity, Long, EmployeeRestaurantJPARepository>
        implements EmployeeRestaurantRepository {

    public EmployeeRestaurantJPARepositoryAdapter(EmployeeRestaurantJPARepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, EmployeeRestaurant.class));
    }

    @Override
    public EmployeeRestaurant findByEmployeeId(Long id) {
        return repository.findByEmployeeId(id)
                .map(entity -> mapper.map(entity, EmployeeRestaurant.class))
                .orElse(null);
    }
}
