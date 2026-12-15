package com.agritrace.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 溯源码二维码生成：内容为消费者可直接打开的溯源页地址
 */
@Component
public class QrCodeUtils {

    @Value("${agri.trace.public-base-url:http://localhost/trace/}")
    private String publicBaseUrl;

    /**
     * @param traceCode 溯源码
     * @param size      图片边长（像素），限制 120-800
     */
    public byte[] generate(String traceCode, int size) {
        int px = Math.max(120, Math.min(size <= 0 ? 300 : size, 800));
        String content = publicBaseUrl.endsWith("/")
                ? publicBaseUrl + traceCode
                : publicBaseUrl + "/" + traceCode;
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>(4);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, px, px, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("二维码生成失败: " + e.getMessage(), e);
        }
    }

    public String contentOf(String traceCode) {
        return publicBaseUrl.endsWith("/") ? publicBaseUrl + traceCode : publicBaseUrl + "/" + traceCode;
    }
}
