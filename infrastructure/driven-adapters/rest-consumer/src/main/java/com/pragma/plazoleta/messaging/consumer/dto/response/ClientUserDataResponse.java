package com.pragma.plazoleta.messaging.consumer.dto.response;

import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

}