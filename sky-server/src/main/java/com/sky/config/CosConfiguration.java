package com.sky.config;

import com.sky.properties.TencentcosOssProperties;
import com.sky.utils.TencentCosUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@Slf4j
public class CosConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public TencentCosUtil tencentCosUtil(TencentcosOssProperties tencentcosOssProperties){
        log.info("开始创建腾讯云COS工具对象：{}", tencentcosOssProperties);
        return new TencentCosUtil(tencentcosOssProperties);
    }
}
