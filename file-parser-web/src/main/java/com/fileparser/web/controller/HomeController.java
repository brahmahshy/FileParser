package com.fileparser.web.controller;

import com.fileparser.core.service.FileConfigService;
import com.fileparser.scheduler.service.FileProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

/**
 * 主页控制器
 * 提供应用首页和概览信息
 */
@Controller
public class HomeController {
    
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
    
    @Autowired
    private FileConfigService fileConfigService;
    
    @Autowired
    private FileProcessService fileProcessService;
    
    /**
     * 应用首页
     */
    @GetMapping("/")
    public String index(Model model) {
        try {
            // 获取配置统计信息
            var configResult = fileConfigService.findAll();
            int totalConfigs = 0;
            int enabledConfigs = 0;
            
            if (configResult.getCode() == 200 && configResult.getData() != null) {
                totalConfigs = configResult.getData().size();
                enabledConfigs = (int) configResult.getData().stream()
                    .filter(config -> config.getEnabled())
                    .count();
            }
            
            // 获取文件处理统计信息
            Map<String, Object> processStats = fileProcessService.getProcessStatistics();
            
            // 添加到模型
            model.addAttribute("totalConfigs", totalConfigs);
            model.addAttribute("enabledConfigs", enabledConfigs);
            model.addAttribute("processStats", processStats);
            
            // 获取可用的特殊处理器数量
            var processorsResult = fileConfigService.getAvailableSpecialProcessors();
            int availableProcessors = 0;
            if (processorsResult.getCode() == 200 && processorsResult.getData() != null) {
                availableProcessors = processorsResult.getData().size();
            }
            model.addAttribute("availableProcessors", availableProcessors);
            
        } catch (Exception e) {
            logger.error("获取首页统计信息失败", e);
            model.addAttribute("error", "获取统计信息失败: " + e.getMessage());
        }
        
        return "index";
    }
    
    /**
     * 关于页面
     */
    @GetMapping("/about")
    public String about() {
        return "about";
    }
}