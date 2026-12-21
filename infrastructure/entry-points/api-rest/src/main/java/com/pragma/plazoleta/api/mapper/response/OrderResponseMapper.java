package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.OrderDetailResponse;
import com.pragma.plazoleta.api.dto.response.OrderEmployeeResponse;
import com.pragma.plazoleta.api.dto.response.OrderResponse;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDetail;
import com.pragma.plazoleta.model.order.OrderEmployee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface OrderResponseMapper {

    @Mapping(target = "date", expression = "java(formatDate(order.getDate()))")
    OrderResponse toOrderResponse(Order order);

    default String formatDate(LocalDateTime date) {
        if (date == null) {
            return "-";
        }
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    OrderDetailResponse toOrderDetailResponse(OrderDetail orderDetail);

    OrderEmployeeResponse toOrderEmployeeResponse(OrderEmployee orderEmployee);
}

