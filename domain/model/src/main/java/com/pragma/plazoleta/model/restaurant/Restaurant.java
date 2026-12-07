package com.pragma.plazoleta.model.restaurant;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Restaurant {

    private Long id;
    private String name;
    private String address;
    private Long ownerId;
    private String cellphone;
    private String urlLogo;
    private String nit;
}
