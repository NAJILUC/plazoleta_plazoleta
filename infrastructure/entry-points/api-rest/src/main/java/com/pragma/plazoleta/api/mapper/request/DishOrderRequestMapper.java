package com.pragma.plazoleta.api.mapper.request;

import com.pragma.plazoleta.api.dto.request.CreateDishOrderRequest;
import com.pragma.plazoleta.model.dishorder.DishOrder;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface DishOrderRequestMapper {

    List<DishOrder> toDishOrderList(List<CreateDishOrderRequest> createDishOrderRequests);

}
