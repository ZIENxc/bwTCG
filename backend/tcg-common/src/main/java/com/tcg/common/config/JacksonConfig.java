package com.tcg.common.config;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson序列化配置类
 * 全局将Long类型序列化为String，避免JavaScript精度丢失
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Configuration
public class JacksonConfig {

    /**
     * 注册自定义模块：Long → String
     * 不替换ObjectMapper，仅添加序列化器，保持Spring Boot自动配置完整
     */
    @Bean
    public SimpleModule longToStringModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(Long.class, ToStringSerializer.instance);
        module.addSerializer(Long.TYPE, ToStringSerializer.instance);
        return module;
    }
}
