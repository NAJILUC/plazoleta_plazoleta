package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.CategoryEntity;
import com.pragma.plazoleta.jpa.entity.RestaurantEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface CategoryJPARepository extends CrudRepository<CategoryEntity, Long>, QueryByExampleExecutor<CategoryEntity> {
}
