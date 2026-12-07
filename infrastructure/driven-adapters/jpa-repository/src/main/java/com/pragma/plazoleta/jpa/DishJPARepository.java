package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface DishJPARepository extends CrudRepository<DishEntity, Long>, QueryByExampleExecutor<DishEntity> {
}
