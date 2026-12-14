package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishOrderEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.dishorder.gateways.DishOrderRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DishOrderOrderJPARepositoryAdapter extends AdapterOperations<DishOrder, DishOrderEntity, Long, DishOrderJPARepository>
        implements DishOrderRepository {

    public DishOrderOrderJPARepositoryAdapter(DishOrderJPARepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, DishOrder.class));
    }
}
