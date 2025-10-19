package com.ironman.product.config;

import com.ironman.product.model.api.RecordStatusResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Getter
@Setter

@Configuration
@ConfigurationProperties(prefix = "record-status")
public class StatusConfig {

    private String enabled;
    private String disabled;
    private List<RecordStatusResponse> statuses;
}
