package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.List;

public interface OrderJPARepository extends CrudRepository<OrderEntity, Long>, QueryByExampleExecutor<OrderEntity> {

    boolean existsByClientIdAndStatusIn(Long clientId, List<String> statuses);
}
