package com.pragma.plazoleta.messagingconsumer.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class MessageRequest {

    private String cellphone;
    private String message;

}
