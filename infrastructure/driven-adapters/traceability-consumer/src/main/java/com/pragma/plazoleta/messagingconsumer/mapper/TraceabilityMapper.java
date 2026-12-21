package com.pragma.plazoleta.messagingconsumer.mapper;


import com.pragma.plazoleta.messagingconsumer.dto.request.CreateTraceabilityRequest;
import com.pragma.plazoleta.model.messaging.MessageModel;
import com.pragma.plazoleta.model.traceability.CreateTraceability;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TraceabilityMapper {

    CreateTraceabilityRequest toRequest(CreateTraceability createTraceability);
}
