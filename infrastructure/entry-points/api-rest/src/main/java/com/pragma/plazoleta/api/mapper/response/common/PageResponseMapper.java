package com.pragma.plazoleta.api.mapper.response.common;

import com.pragma.plazoleta.api.dto.response.common.PageResponse;
import com.pragma.plazoleta.model.pagination.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.function.Function;

public final class PageResponseMapper {

    private PageResponseMapper() {
    }

     public static <S, T> PageResponse<T> toResponse(PageResult<S> pageResult, Function<S, T> mapper) {
        return new PageResponse<>(
                pageResult.getContent()
                        .stream()
                        .map(mapper)
                        .toList(),
                pageResult.getPage(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages()
        );
    }
}

