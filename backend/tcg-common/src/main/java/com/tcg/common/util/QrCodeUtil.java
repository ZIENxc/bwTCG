package com.tcg.common.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码生成工具类
 * 提供二维码生成功能
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class QrCodeUtil {

    /**
     * 默认二维码宽度
     */
    private static final int DEFAULT_WIDTH = 300;

    /**
     * 默认二维码高度
     */
    private static final int DEFAULT_HEIGHT = 300;

    /**
     * 生成二维码图片字节数组
     *
     * @param content 二维码内容
     * @return 二维码图片字节数组（PNG格式）
     */
    public byte[] generateQrCode(String content) {
        return generateQrCode(content, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * 生成二维码图片字节数组
     *
     * @param content 二维码内容
     * @param width   二维码宽度
     * @param height  二维码高度
     * @return 二维码图片字节数组（PNG格式）
     */
    public byte[] generateQrCode(String content, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
                return outputStream.toByteArray();
            }

        } catch (Exception e) {
            log.error("二维码生成失败", e);
            throw new BusinessException(ResultCode.FAIL, "二维码生成失败");
        }
    }

    /**
     * 生成二维码图片并保存到文件
     *
     * @param content  二维码内容
     * @param filePath 保存的文件路径
     */
    public void generateQrCodeToFile(String content, String filePath) {
        generateQrCodeToFile(content, filePath, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * 生成二维码图片并保存到文件
     *
     * @param content  二维码内容
     * @param filePath 保存的文件路径
     * @param width    二维码宽度
     * @param height   二维码高度
     */
    public void generateQrCodeToFile(String content, String filePath, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", java.nio.file.Path.of(filePath));

            log.info("二维码生成成功: {}", filePath);

        } catch (IOException e) {
            log.error("二维码生成失败", e);
            throw new BusinessException(ResultCode.FAIL, "二维码生成失败");
        } catch (Exception e) {
            log.error("二维码生成异常", e);
            throw new BusinessException(ResultCode.FAIL, "二维码生成异常");
        }
    }
}