package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "sky.tencentcos")
@Data
public class TencentcosOssProperties {

    private String region;
    private String secretId;
    private String secretKey;
    private String bucketName;

}
