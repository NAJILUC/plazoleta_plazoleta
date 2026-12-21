package com.pragma.plazoleta.messaging.consumer.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ClientUserDataResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String cellphone;
    private String email;

}