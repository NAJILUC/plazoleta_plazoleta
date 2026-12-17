package com.pragma.plazoleta.model.messaging.gateways;

import com.pragma.plazoleta.model.messaging.MessageModel;

public interface MessagingGateway {

    void sendMessage(MessageModel messageModel);
}
