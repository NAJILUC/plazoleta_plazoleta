package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.List;
import java.util.Set;

public interface DishJPARepository extends CrudRepository<DishEntity, Long>, QueryByExampleExecutor<DishEntity> {

    @Query("""
            SELECT d
            FROM DishEntity d
            WHERE d.restaurantId = :restaurantId
            AND d.active = true
            AND (:categoryId IS NULL OR d.category.id = :categoryId)
            """)
    Page<DishEntity> findAllActiveByRestaurantId(
            @Param("restaurantId") Long restaurantId,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
            SELECT d
            FROM DishEntity d
            WHERE d.id IN :dishesId
            AND d.restaurantId = :restaurantId
            AND d.active = true
            """)
    List<DishEntity> findAllActiveByIdsAndRestaurantId(
            @Param("dishesId") Set<Long> dishesId,
            @Param("restaurantId") Long restaurantId
    );
}
