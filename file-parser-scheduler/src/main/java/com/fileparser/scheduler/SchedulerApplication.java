package com.fileparser.scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 文件解析调度器应用启动类
 */
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {
    "com.fileparser.common",
    "com.fileparser.core",
    "com.fileparser.scheduler"
})
public class SchedulerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SchedulerApplication.class, args);
    }
}