package com.pragma.plazoleta.model.dish;

import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Dish {

    private Long id;
    private String name;
    private Category category;
    private String description;
    private Long price;
    private Long restaurantId;
    private String urlImage;
    private Boolean active;
}
