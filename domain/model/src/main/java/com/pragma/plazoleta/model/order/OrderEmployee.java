package com.pragma.plazoleta.model.order;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderEmployee {

    private Long orderId;
    private Long employeeId;
}
