package com.ironman.product.mapper;

import com.ironman.product.config.StatusConfig;
import com.ironman.product.model.api.RecordStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class MapStatus {
    private final StatusConfig statusConfig;

    public RecordStatusResponse mappingStatus(String status) {
        return statusConfig.getStatuses().stream()
                .filter(s -> s.getCode().equals(status))
                .findFirst()
                .orElse(null);
    }
}
