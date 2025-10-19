package com.ironman.product.service.impl;

import com.ironman.product.config.StatusConfig;
import com.ironman.product.mapper.CategoryMapper;
import com.ironman.product.model.api.CategoryDetailResponse;
import com.ironman.product.model.api.CategoryOverviewResponse;
import com.ironman.product.model.api.CategoryRequest;
import com.ironman.product.model.api.CategoryResponse;
import com.ironman.product.model.entity.Category;
import com.ironman.product.repository.CategoryRepository;
import com.ironman.product.service.CategoryService;
import com.ironman.product.util.StringHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.ironman.product.exception.ExceptionCatalog.CATEGORY_NOT_FOUND;
import static com.ironman.product.util.Constant.REPLACEMENT_CHARACTER;
import static java.util.Optional.ofNullable;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final StatusConfig statusConfig;

    @Override
    public Flux<CategoryOverviewResponse> findAll() {
        return categoryRepository.findAll()
                .map(categoryMapper::toOverviewResponse);
    }

    @Override
    public Mono<CategoryDetailResponse> findById(Integer categoryId) {
        return getCategoryOrThrow(categoryId)
                .map(categoryMapper::toDetailResponse);
    }

    @Override
    public Mono<CategoryResponse> create(CategoryRequest categoryRequest) {
        var category = categoryMapper.toEntity(categoryRequest);
        category.setStatus(statusConfig.getEnabled());
        category.setUrlKey(generateUrlKey(categoryRequest.getName()));

        return categoryRepository.save(category)
                .map(categoryMapper::toResponse);
    }

    @Override
    public Mono<CategoryResponse> update(Integer categoryId, CategoryRequest categoryRequest) {
        return getCategoryOrThrow(categoryId)
                .flatMap(existingCategory -> {
                    categoryMapper.updateEntity(existingCategory, categoryRequest);
                    existingCategory.setUrlKey(generateUrlKey(categoryRequest.getName()));
                    return categoryRepository.save(existingCategory);
                })
                .map(categoryMapper::toResponse);
    }

    @Override
    public Mono<CategoryResponse> disable(Integer categoryId) {
        return getCategoryOrThrow(categoryId)
                .flatMap(existingCategory -> {
                    existingCategory.setStatus(statusConfig.getDisabled());
                    return categoryRepository.save(existingCategory);
                })
                .map(categoryMapper::toResponse);
    }

    private Mono<Category> getCategoryOrThrow(Integer categoryId) {
        return categoryRepository.findById(categoryId)
                .switchIfEmpty(Mono.error(CATEGORY_NOT_FOUND.buildException(categoryId)));
    }

    private String generateUrlKey(String input) {
        return ofNullable(input)
                .map(StringHelper::removeAccents)
                .map(StringHelper::removePunctuation)
                .map(value -> StringHelper.replaceWhitespace(value, REPLACEMENT_CHARACTER))
                .map(String::toLowerCase)
                .orElse(input);
    }
}
