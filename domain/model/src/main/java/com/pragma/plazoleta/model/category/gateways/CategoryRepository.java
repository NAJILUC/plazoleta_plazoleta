package com.pragma.plazoleta.model.category.gateways;

import com.pragma.plazoleta.model.category.Category;

public interface CategoryRepository {

    Category findById(Long id);
}
