package com.pragma.plazoleta.messaging.consumer.mapper;

import com.pragma.plazoleta.messaging.consumer.dto.response.ClientUserDataResponse;
import com.pragma.plazoleta.model.user.BasicUserData;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ClientUserDataMapper {

    BasicUserData toClientUserData(ClientUserDataResponse clientUserDataResponse);
}
