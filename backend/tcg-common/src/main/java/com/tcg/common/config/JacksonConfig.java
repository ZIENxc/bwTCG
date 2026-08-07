package com.tcg.common.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Jackson序列化配置类
 * 全局将Long类型序列化为String，避免JavaScript精度丢失
 * 同时支持时间戳（毫秒）反序列化为LocalDateTime
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Configuration
public class JacksonConfig {

    /**
     * 注册自定义模块：
     * 1. Long → String 序列化，避免前端JS精度丢失
     * 2. 时间戳(毫秒) → LocalDateTime 反序列化，兼容前端el-date-picker的value-format="x"
     * 不替换ObjectMapper，仅添加模块，保持Spring Boot自动配置完整
     */
    @Bean
    public SimpleModule customModule() {
        SimpleModule module = new SimpleModule();
        // Long → String 序列化
        module.addSerializer(Long.class, ToStringSerializer.instance);
        module.addSerializer(Long.TYPE, ToStringSerializer.instance);
        // 时间戳(毫秒) → LocalDateTime 反序列化
        module.addDeserializer(LocalDateTime.class, new TimestampLocalDateTimeDeserializer());
        return module;
    }

    /**
     * LocalDateTime反序列化器
     * 支持两种格式：
     * 1. 数字时间戳（毫秒），如 1786204800000
     * 2. ISO字符串，如 "2026-08-07T10:00:00"
     */
    private static class TimestampLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String text = p.getValueAsString();
            if (text == null || text.isEmpty()) {
                return null;
            }
            // 尝试按时间戳（毫秒）解析
            try {
                long timestamp = Long.parseLong(text);
                return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
            } catch (NumberFormatException e) {
                // 不是数字，按ISO字符串解析
                return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
        }
    }
}
