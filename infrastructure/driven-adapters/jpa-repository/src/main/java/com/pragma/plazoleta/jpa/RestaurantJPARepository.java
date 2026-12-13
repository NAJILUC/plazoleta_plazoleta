package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.Optional;

public interface RestaurantJPARepository extends CrudRepository<RestaurantEntity, Long>, QueryByExampleExecutor<RestaurantEntity> {

    Optional<RestaurantEntity> findByOwnerId(Long ownerId);


    Page<RestaurantEntity> findAllByNameContainingIgnoreCase(String search, Pageable pageable);
}
