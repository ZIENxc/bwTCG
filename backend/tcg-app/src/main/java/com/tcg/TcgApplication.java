package com.tcg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * TCG集换式卡牌店小程序 - 启动类
 * 应用程序入口点
 *
 * @author TCG Team
 * @version 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.tcg")
@MapperScan(basePackages = {"com.tcg.user.mapper", "com.tcg.activity.mapper", "com.tcg.mall.mapper"})
public class TcgApplication {

    /**
     * 应用程序主入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(TcgApplication.class, args);
    }
}