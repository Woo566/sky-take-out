package com.sky.utils;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.region.Region;
import com.sky.properties.TencentcosOssProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Slf4j
@Component
public class TencentCosUtil {

    private final TencentcosOssProperties tencentcosOssProperties;

    public TencentCosUtil(TencentcosOssProperties tencentcosOssProperties) {
        this.tencentcosOssProperties = tencentcosOssProperties;
    }

    /**
     * 文件上传
     *
     * @param bytes      文件字节数组
     * @param objectName 文件在cos中的路径名称
     * @return 文件外网访问url
     */
    public String upload(byte[] bytes, String objectName) {
        String secretId = tencentcosOssProperties.getSecretId();
        String secretKey = tencentcosOssProperties.getSecretKey();
        String bucketName = tencentcosOssProperties.getBucketName();
        String region = tencentcosOssProperties.getRegion();

        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        COSClient cosClient = new COSClient(cred, clientConfig);

        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            cosClient.putObject(bucketName, objectName, byteArrayInputStream, null);
        } catch (CosServiceException oe) {
            log.error("COS服务端异常, ErrorCode:{}, RequestId:{}, Message:{}",
                    oe.getErrorCode(), oe.getRequestId(), oe.getErrorMessage());
            throw new RuntimeException("文件上传失败：" + oe.getErrorMessage(), oe);
        } catch (CosClientException ce) {
            log.error("COS客户端异常, Message:{}", ce.getMessage());
            throw new RuntimeException("文件上传失败：" + ce.getMessage(), ce);
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }

        StringBuilder stringBuilder = new StringBuilder("https://");
        stringBuilder
                .append(bucketName)
                .append(".cos.")
                .append(region)
                .append(".myqcloud.com/")
                .append(objectName);

        log.info("文件上传到:{}", stringBuilder.toString());
        return stringBuilder.toString();
    }
}