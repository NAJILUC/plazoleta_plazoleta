package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.jpa.helper.PageMapping;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.pagination.PageResult;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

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

    @Override
    public PageResult<Dish> findAllActives(int page, int size, String orderBy, String order, Long restaurantId, Long categoryId) {
        Pageable pageable = PageMapping.createPageable(page, size, orderBy, order);

        Page<DishEntity> result =
                repository.findAllActiveByRestaurantId(restaurantId, categoryId, pageable
                );

        return PageMapping.toPageResult(result, this::toEntity);
    }

    @Override
    public List<Dish> findAllActiveByIdsAndRestaurantId(Set<Long> dishesId, Long restaurantId) {
        return toList(repository.findAllActiveByIdsAndRestaurantId(dishesId, restaurantId));
    }
}
