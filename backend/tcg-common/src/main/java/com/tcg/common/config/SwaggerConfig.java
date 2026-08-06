package com.tcg.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/Knife4j配置类
 * 配置API文档信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Configuration
public class SwaggerConfig {

    /**
     * 应用名称
     */
    @Value("${spring.application.name:TCG集换式卡牌店小程序}")
    private String applicationName;

    /**
     * 配置OpenAPI文档信息
     *
     * @return OpenAPI配置
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(applicationName + " API")
                        .version("1.0.0")
                        .description("TCG集换式卡牌店小程序后端API文档\n"
                                + "## 模块说明\n"
                                + "- **用户模块**: 微信登录、用户信息管理\n"
                                + "- **活动模块**: 活动发布、报名、签到、战绩、积分\n"
                                + "- **商城模块**: 商品管理、购物车、订单、支付、退款\n"
                                + "- **商家模块**: 商家登录、活动管理、商品管理、订单管理\n")
                        .contact(new Contact()
                                .name("TCG Team")
                                .email("tcg@example.com")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .schemaRequirement("Bearer Authentication",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .bearerFormat("JWT")
                                .scheme("bearer")
                                .description("请在登录接口获取Token后，在此处填入"));
    }
}