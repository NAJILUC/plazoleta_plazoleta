package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.CategoryEntity;
import com.pragma.plazoleta.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryJPARepositoryAdapter extends AdapterOperations<Category, CategoryEntity, Long, CategoryJPARepository>
        implements CategoryRepository {

    public CategoryJPARepositoryAdapter(CategoryJPARepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Category.class));
    }
}
