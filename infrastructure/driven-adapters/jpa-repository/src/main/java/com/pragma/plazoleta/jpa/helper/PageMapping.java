package com.pragma.plazoleta.jpa.helper;

import com.pragma.plazoleta.model.pagination.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

public final class PageMapping {

    private PageMapping() {
    }

    public static Pageable createPageable(int page, int size, String orderBy, String order) {

        Sort.Direction direction = Sort.Direction.fromString(order);

        Sort sort = Sort.by(direction, orderBy);

        return PageRequest.of(page, size, sort);
    }

    public static <T, R> PageResult<R> toPageResult(Page<T> page, Function<T, R> mapper) {
        return new PageResult<>(
                page.getContent().stream()
                        .map(mapper)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}