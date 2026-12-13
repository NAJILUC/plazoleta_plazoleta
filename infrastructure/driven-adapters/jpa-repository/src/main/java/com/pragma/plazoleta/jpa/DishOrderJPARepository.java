package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishOrderEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface DishOrderJPARepository extends CrudRepository<DishOrderEntity, Long>, QueryByExampleExecutor<DishOrderEntity> {
}
