package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.jpa.helper.PageMapping;
import com.pragma.plazoleta.model.pagination.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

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

    @Override
    public PageResult<Restaurant> findAll(int page, int size, String search, String orderBy, String order) {
        Pageable pageable = PageMapping.createPageable(page, size, orderBy, order);

        Page<RestaurantEntity> result =
                repository.findAllByNameContainingIgnoreCase(
                        search == null ? "" : search,
                        pageable
                );

        return PageMapping.toPageResult(result, this::toEntity);
    }
}
