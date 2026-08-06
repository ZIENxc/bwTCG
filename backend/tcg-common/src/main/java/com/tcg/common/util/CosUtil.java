package com.tcg.common.util;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.region.Region;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 腾讯云COS文件上传工具类
 * 提供文件上传、删除等功能
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class CosUtil {

    /**
     * COS客户端
     */
    private final COSClient cosClient;

    /**
     * 存储桶名称
     */
    @Value("${tcg.cos.bucket:}")
    private String bucketName;

    /**
     * CDN访问域名
     */
    @Value("${tcg.cos.cdn-domain:}")
    private String cdnDomain;

    /**
     * 构造方法，初始化COS客户端
     *
     * @param secretId  腾讯云SecretId
     * @param secretKey 腾讯云SecretKey
     * @param region    存储桶所在地域
     */
    public CosUtil(
            @Value("${tcg.cos.secret-id:}") String secretId,
            @Value("${tcg.cos.secret-key:}") String secretKey,
            @Value("${tcg.cos.region:ap-shanghai}") String region) {

        BasicCOSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        this.cosClient = new COSClient(credentials, clientConfig);
    }

    /**
     * 上传文件到COS
     *
     * @param file     上传的文件
     * @param dir      存储目录（如: product, avatar）
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file, String dir) {
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String key = dir + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        try (InputStream inputStream = file.getInputStream()) {
            cosClient.putObject(bucketName, key, inputStream, null);

            String url = cdnDomain + "/" + key;
            log.info("文件上传成功: key={}, url={}", key, url);
            return url;

        } catch (IOException e) {
            log.error("文件读取失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL, "文件读取失败");
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL, "文件上传到COS失败");
        }
    }

    /**
     * 上传图片到COS（带格式和大小校验）
     *
     * @param file 上传的图片文件
     * @param dir  存储目录
     * @return 图片访问URL
     */
    public String uploadImage(MultipartFile file, String dir) {
        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORTED, "只支持图片格式");
        }

        // 校验文件大小（最大5MB）
        long maxSize = 5 * 1024 * 1024L;
        if (file.getSize() > maxSize) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEED, "图片大小不能超过5MB");
        }

        return uploadFile(file, dir);
    }

    /**
     * 删除COS上的文件
     *
     * @param key 文件键（不含存储桶和域名）
     */
    public void deleteFile(String key) {
        try {
            cosClient.deleteObject(bucketName, key);
            log.info("文件删除成功: key={}", key);
        } catch (Exception e) {
            log.error("文件删除失败: key={}", key, e);
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（含点）
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".jpg";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    /**
     * 关闭COS客户端
     */
    public void shutdown() {
        cosClient.shutdown();
    }
}