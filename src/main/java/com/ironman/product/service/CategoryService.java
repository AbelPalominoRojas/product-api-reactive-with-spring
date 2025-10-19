package com.ironman.product.service;

import com.ironman.product.model.api.CategoryDetailResponse;
import com.ironman.product.model.api.CategoryOverviewResponse;
import com.ironman.product.model.api.CategoryRequest;
import com.ironman.product.model.api.CategoryResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CategoryService {
    Flux<CategoryOverviewResponse> findAll();

    Mono<CategoryDetailResponse> findById(Integer categoryId);

    Mono<CategoryResponse> create(CategoryRequest categoryRequest);

    Mono<CategoryResponse> update(Integer categoryId, CategoryRequest categoryRequest);

    Mono<CategoryResponse> disable(Integer categoryId);
}
