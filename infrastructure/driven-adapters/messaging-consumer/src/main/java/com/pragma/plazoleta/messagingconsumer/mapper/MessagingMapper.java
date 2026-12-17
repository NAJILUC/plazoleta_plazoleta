package com.pragma.plazoleta.messagingconsumer.mapper;


import com.pragma.plazoleta.messagingconsumer.dto.request.MessageRequest;
import com.pragma.plazoleta.model.messaging.MessageModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface MessagingMapper {

    MessageRequest toMessageMapper(MessageModel messageModel);
}
