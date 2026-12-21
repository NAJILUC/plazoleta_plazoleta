package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishOrderEntity;
import com.pragma.plazoleta.jpa.entity.OrderEntity;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.jpa.helper.PageMapping;
import com.pragma.plazoleta.jpa.mapper.OrderDetailProjectionMapper;
import com.pragma.plazoleta.jpa.projection.OrderDetailProjection;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderEmployee;
import com.pragma.plazoleta.model.order.OrderStatusEnum;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.pagination.PageResult;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class OrderJPARepositoryAdapter extends AdapterOperations<Order, OrderEntity, Long, OrderJPARepository>
        implements OrderRepository {

    private final DishOrderJPARepository dishOrderJPARepository;
    private final ObjectMapper mapper;
    private final OrderDetailProjectionMapper orderDetailProjectionMapper;

    public OrderJPARepositoryAdapter(OrderJPARepository repository, ObjectMapper mapper, DishOrderJPARepository dishOrderJPARepository,
                                     OrderDetailProjectionMapper orderDetailProjectionMapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Order.class));
        this.dishOrderJPARepository = dishOrderJPARepository;
        this.mapper = mapper;
        this.orderDetailProjectionMapper = orderDetailProjectionMapper;
    }

    @Override
    public boolean clientHasActiveOrder(Long clientId) {
        List<String> activeStatuses = List.of(
                OrderStatusEnum.PENDING.getName(),
                OrderStatusEnum.IN_PREPARATION.getName(),
                OrderStatusEnum.READY.getName()
        );

        return repository.existsByClientIdAndStatusIn(clientId, activeStatuses);
    }

    @Transactional
    @Override
    public Order saveWithDetails(Order order, List<DishOrder> dishOrders) {

        OrderEntity orderEntity = repository.save(toData(order));

        List<DishOrderEntity> details = dishOrders.stream()
                .map(dishOrder -> {
                    dishOrder.setOrderId(orderEntity.getId());
                    return mapper.map(dishOrder, DishOrderEntity.class);
                })
                .toList();

        dishOrderJPARepository.saveAll(details);
        return toEntity(orderEntity);
    }

    @Override
    public PageResult<OrderDetail> findOrdersByRestaurantAndStatus(int page, int size, String orderBy, String order, Long restaurantId, String status) {
        Pageable pageable = PageMapping.createPageable(page, size, orderBy, order);
        Page<OrderDetailProjection> projections = repository.findOrdersByRestaurantAndStatus(restaurantId, status, pageable);
        return PageMapping.toPageResult(projections, orderDetailProjectionMapper::toDomain);
    }

    @Override
    public int assignOrder(Long orderId, Long chefId, Long restaurantId) {
        return repository.assignOrder(orderId, chefId, restaurantId);
    }

    @Override
    public List<OrderEmployee> findOrdersByRestaurantIdAndStatus(Long restaurantId, String status) {
        List<OrderEntity> orderEntities = repository.findByRestaurantIdAndStatus(restaurantId, status);
        return orderEntities.stream()
                .map(orderEntity -> OrderEmployee.builder()
                        .orderId(orderEntity.getId())
                        .employeeId(orderEntity.getChefId())
                        .build())
                .toList();
    }
}
