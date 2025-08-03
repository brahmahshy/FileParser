package com.fileparser.web.controller;

import com.fileparser.common.util.Result;
import com.fileparser.scheduler.task.FileProcessScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * 调度器管理控制器
 * 提供调度器状态查看和手动触发功能
 */
@Controller
@RequestMapping("/scheduler")
public class SchedulerController {
    
    private static final Logger logger = LoggerFactory.getLogger(SchedulerController.class);
    
    @Autowired
    private FileProcessScheduler fileProcessScheduler;
    
    /**
     * 显示调度器状态页面
     */
    @GetMapping
    public String index(Model model) {
        try {
            Map<String, Object> status = fileProcessScheduler.getSchedulerStatus();
            model.addAttribute("status", status);
        } catch (Exception e) {
            logger.error("获取调度器状态失败", e);
            model.addAttribute("error", "获取调度器状态失败: " + e.getMessage());
        }
        
        return "scheduler/index";
    }
    
    /**
     * 手动触发文件扫描和处理
     */
    @PostMapping("/trigger-scan")
    public String triggerScan(RedirectAttributes redirectAttributes) {
        try {
            fileProcessScheduler.triggerScanAndProcess();
            redirectAttributes.addFlashAttribute("success", "文件扫描和处理任务已触发");
        } catch (Exception e) {
            logger.error("触发文件扫描失败", e);
            redirectAttributes.addFlashAttribute("error", "触发文件扫描失败: " + e.getMessage());
        }
        
        return "redirect:/scheduler";
    }
    
    /**
     * 手动触发失败文件重试
     */
    @PostMapping("/trigger-retry")
    public String triggerRetry(RedirectAttributes redirectAttributes) {
        try {
            fileProcessScheduler.triggerRetryFailed();
            redirectAttributes.addFlashAttribute("success", "失败文件重试任务已触发");
        } catch (Exception e) {
            logger.error("触发失败文件重试失败", e);
            redirectAttributes.addFlashAttribute("error", "触发失败文件重试失败: " + e.getMessage());
        }
        
        return "redirect:/scheduler";
    }
    
    /**
     * 启用/禁用调度器
     */
    @PostMapping("/toggle")
    public String toggleScheduler(@RequestParam boolean enabled, RedirectAttributes redirectAttributes) {
        try {
            fileProcessScheduler.setSchedulerEnabled(enabled);
            redirectAttributes.addFlashAttribute("success", 
                enabled ? "调度器已启用" : "调度器已禁用");
        } catch (Exception e) {
            logger.error("切换调度器状态失败", e);
            redirectAttributes.addFlashAttribute("error", "切换调度器状态失败: " + e.getMessage());
        }
        
        return "redirect:/scheduler";
    }
    
    /**
     * AJAX接口：获取调度器状态
     */
    @GetMapping("/status")
    @ResponseBody
    public Result<Map<String, Object>> getStatus() {
        try {
            Map<String, Object> status = fileProcessScheduler.getSchedulerStatus();
            return Result.success(status);
        } catch (Exception e) {
            logger.error("获取调度器状态失败", e);
            return Result.error("获取调度器状态失败: " + e.getMessage());
        }
    }
    
    /**
     * AJAX接口：手动触发文件扫描
     */
    @PostMapping("/api/trigger-scan")
    @ResponseBody
    public Result<String> apiTriggerScan() {
        try {
            fileProcessScheduler.triggerScanAndProcess();
            return Result.success("文件扫描和处理任务已触发");
        } catch (Exception e) {
            logger.error("触发文件扫描失败", e);
            return Result.error("触发文件扫描失败: " + e.getMessage());
        }
    }
    
    /**
     * AJAX接口：手动触发失败文件重试
     */
    @PostMapping("/api/trigger-retry")
    @ResponseBody
    public Result<String> apiTriggerRetry() {
        try {
            fileProcessScheduler.triggerRetryFailed();
            return Result.success("失败文件重试任务已触发");
        } catch (Exception e) {
            logger.error("触发失败文件重试失败", e);
            return Result.error("触发失败文件重试失败: " + e.getMessage());
        }
    }
    
    /**
     * AJAX接口：启用/禁用调度器
     */
    @PostMapping("/api/toggle")
    @ResponseBody
    public Result<String> apiToggleScheduler(@RequestParam boolean enabled) {
        try {
            fileProcessScheduler.setSchedulerEnabled(enabled);
            return Result.success(enabled ? "调度器已启用" : "调度器已禁用");
        } catch (Exception e) {
            logger.error("切换调度器状态失败", e);
            return Result.error("切换调度器状态失败: " + e.getMessage());
        }
    }
}