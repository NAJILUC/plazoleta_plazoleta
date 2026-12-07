package com.pragma.plazoleta.model.category;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Category {

    private Long id;
    private String name;
    private String description;
}
