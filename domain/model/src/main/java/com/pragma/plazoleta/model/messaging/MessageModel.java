package com.pragma.plazoleta.model.messaging;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class MessageModel {

    private String cellphone;
    private String message;
}
