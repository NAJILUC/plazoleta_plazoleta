package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderEntity;
import com.pragma.plazoleta.jpa.projection.OrderDetailProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.query.QueryByExampleExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OrderJPARepository extends CrudRepository<OrderEntity, Long>, QueryByExampleExecutor<OrderEntity> {

    boolean existsByClientIdAndStatusIn(Long clientId, List<String> statuses);

    @Query(
            value = """                    
                    SELECT p.id AS id,
                           p.id_cliente AS "clientId",
                           p.fecha AS "date",
                           p.estado AS "status",
                           p.id_chef AS "chefId",
                           p.id_restaurante AS "restaurantId",
                      (SELECT COALESCE(json_agg(json_build_object('dishId', pl.id, 'quantity', pp.cantidad, 'dishName', pl.nombre)), '[]'::JSON)::text
                       FROM pedidos_platos pp
                       INNER JOIN platos pl ON pl.id = pp.id_plato
                       WHERE pp.id_pedido = p.id) AS dishes
                    FROM pedidos p
                    WHERE p.id_restaurante = :restaurantId
                      AND (:status IS NULL
                           OR p.estado = :status)
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM pedidos p
                    WHERE p.id_restaurante = :restaurantId
                      AND (:status IS NULL
                           OR p.estado = :status)
                    """,
            nativeQuery = true
    )
    Page<OrderDetailProjection> findOrdersByRestaurantAndStatus(
            @Param("restaurantId") Long restaurantId,
            @Param("status") String status,
            Pageable pageable
    );

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE pedidos
            SET id_chef = :chefId,
                estado = 'EN_PREPARACION'
            WHERE id = :orderId
              AND id_restaurante = :restaurantId
              AND estado = 'PENDIENTE'
              AND id_chef IS NULL
            """, nativeQuery = true)
    int assignOrder(@Param("orderId") Long orderId, @Param("chefId") Long chefId, @Param("restaurantId") Long restaurantId);

    List<OrderEntity> findByRestaurantIdAndStatus(Long restaurantId, String status);
}
