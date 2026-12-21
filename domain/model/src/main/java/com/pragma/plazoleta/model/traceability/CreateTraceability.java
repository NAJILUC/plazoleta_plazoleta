package com.pragma.plazoleta.model.traceability;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreateTraceability {

    private Long orderId;
    private Long clientId;
    private String clientEmail;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;
    private String employeeEmail;
}
