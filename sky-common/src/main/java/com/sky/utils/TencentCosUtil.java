package com.sky.utils;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.region.Region;
import com.sky.properties.TencentcosOssProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Component
@Data
@Slf4j
public class TencentCosUtil {
    @Autowired
    private TencentcosOssProperties tencentcosOssProperties;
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
        // 1.创建cos客户端
        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        COSClient cosClient = new COSClient(cred, clientConfig);

        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            //上传
            cosClient.putObject(bucketName, objectName, byteArrayInputStream, null);
        } catch (CosServiceException oe) {
            System.out.println("Caught an CosServiceException, 请求到达COS，但服务端返回错误");
            System.out.println("Error Message:" + oe.getErrorMessage());
            System.out.println("Error Code:" + oe.getErrorCode());
            System.out.println("Request ID:" + oe.getRequestId());
        } catch (CosClientException ce) {
            System.out.println("Caught an CosClientException,客户端内部异常，网络等问题");
            System.out.println("Error Message:" + ce.getMessage());
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }

        // 拼接访问地址 https://bucket-125xxxx.cos.ap-guangzhou.myqcloud.com/objectName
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
