package com.pragma.plazoleta.messagingconsumer.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreateTraceabilityRequest {

    private Long orderId;
    private Long clientId;
    private String clientEmail;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;
    private String employeeEmail;

}
