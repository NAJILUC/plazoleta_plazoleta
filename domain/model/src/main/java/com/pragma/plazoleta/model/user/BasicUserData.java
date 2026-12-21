package com.pragma.plazoleta.model.user;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class BasicUserData {

    private Long id;
    private String firstName;
    private String lastName;
    private String cellphone;
    private String email;
}
