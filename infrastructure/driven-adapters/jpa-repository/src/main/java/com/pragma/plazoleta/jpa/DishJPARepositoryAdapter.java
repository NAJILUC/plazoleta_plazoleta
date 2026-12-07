package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DishJPARepositoryAdapter extends AdapterOperations<Dish, DishEntity, Long, DishJPARepository>
        implements DishRepository {

    public DishJPARepositoryAdapter(DishJPARepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Dish.class));
    }
}
