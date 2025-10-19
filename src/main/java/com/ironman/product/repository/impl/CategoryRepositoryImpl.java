package com.ironman.product.repository.impl;

import com.ironman.product.model.entity.Category;
import com.ironman.product.repository.CategoryRepository;
import com.ironman.product.repository.jpa.CategoryRepositoryJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryRepositoryJpa categoryRepositoryJpa;

    @Override
    public Flux<Category> findAll() {
        return Mono.fromCallable(categoryRepositoryJpa::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Category> findById(int id) {
        return Mono.fromCallable(() -> categoryRepositoryJpa.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .filter(Optional::isPresent)
                .map(Optional::get)
                .switchIfEmpty(Mono.empty());
    }

    @Override
    public Mono<Category> save(Category category) {
        return Mono.fromCallable(() -> categoryRepositoryJpa.save(category))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
