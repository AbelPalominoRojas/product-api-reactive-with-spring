package com.ironman.product.repository;

import com.ironman.product.model.entity.Category;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CategoryRepository {
    Flux<Category> findAll();

    Mono<Category> findById(int id);

    Mono<Category> save(Category category);
}
