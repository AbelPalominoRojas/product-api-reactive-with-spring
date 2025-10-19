package com.ironman.product.expose.web;

import com.ironman.product.model.api.CategoryDetailResponse;
import com.ironman.product.model.api.CategoryOverviewResponse;
import com.ironman.product.model.api.CategoryRequest;
import com.ironman.product.model.api.CategoryResponse;
import com.ironman.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Component
public class CategoriesApiImpl implements CategoriesApiDelegate {
    private final CategoryService categoryService;

    @Override
    public Mono<ResponseEntity<Flux<CategoryOverviewResponse>>> getCategories(ServerWebExchange exchange) {
        return Mono.just(ResponseEntity.ok(categoryService.findAll()));
    }

    @Override
    public Mono<ResponseEntity<CategoryDetailResponse>> getCategoryById(Integer categoryId, ServerWebExchange exchange) {
        return categoryService.findById(categoryId)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<CategoryResponse>> createCategory(Mono<CategoryRequest> categoryRequest, ServerWebExchange exchange) {
        return categoryRequest.flatMap(categoryService::create)
                .map(category -> ResponseEntity.status(HttpStatus.CREATED).body(category));
    }

    @Override
    public Mono<ResponseEntity<CategoryResponse>> updateCategory(Integer categoryId, Mono<CategoryRequest> categoryRequest, ServerWebExchange exchange) {
        return categoryRequest.flatMap(request -> categoryService.update(categoryId, request))
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteCategory(Integer categoryId, ServerWebExchange exchange) {
        return categoryService.disable(categoryId)
                .map(category -> ResponseEntity.noContent().build());
    }
}
