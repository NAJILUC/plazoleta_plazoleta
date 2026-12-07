package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import static org.hibernate.internal.util.PropertiesHelper.map;

@Repository
public class RestaurantJPARepositoryAdapter extends AdapterOperations<Restaurant, RestaurantEntity, Long, RestaurantJPARepository>
        implements RestaurantRepository {

    public RestaurantJPARepositoryAdapter(RestaurantJPARepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Restaurant.class));
    }

    @Override
    public Restaurant findByOwnerId(Long ownerId) {
        return repository.findByOwnerId(ownerId)
                .map(entity -> mapper.map(entity, Restaurant.class))
                .orElse(null);
    }
}
