package com.fileparser.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 文件解析器Web应用启动类
 */
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {
    "com.fileparser.common",
    "com.fileparser.core",
    "com.fileparser.scheduler",
    "com.fileparser.web"
})
public class WebApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WebApplication.class, args);
    }
}