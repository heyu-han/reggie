package com.itheima.reggie;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

/**
 * 瑞吉外卖 - 项目启动类
 */
@Slf4j
@SpringBootApplication
@ServletComponentScan  // 扫描@WebFilter等Servlet组件，使LoginCheckFilter自动注册生效
public class ReggieApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReggieApplication.class, args);
        log.info("瑞吉外卖项目启动成功...");
    }
}
