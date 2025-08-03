package com.fileparser.scheduler.task;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.entity.FileRecord;
import com.fileparser.core.service.FileConfigService;
import com.fileparser.scheduler.service.FileScanService;
import com.fileparser.scheduler.service.FileProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 文件处理定时调度器
 * 负责定期扫描文件并进行处理
 */
@Component
public class FileProcessScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(FileProcessScheduler.class);
    
    @Autowired
    private FileConfigService fileConfigService;
    
    @Autowired
    private FileScanService fileScanService;
    
    @Autowired
    private FileProcessService fileProcessService;
    
    /**
     * 是否启用定时任务
     */
    @Value("${file.parser.scheduler.enabled:true}")
    private boolean schedulerEnabled;
    
    /**
     * 最大重试次数
     */
    @Value("${file.parser.scheduler.max-retry:3}")
    private int maxRetryCount;
    
    /**
     * 批处理大小
     */
    @Value("${file.parser.scheduler.batch-size:50}")
    private int batchSize;
    
    /**
     * 主要的文件扫描和处理任务
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    public void scanAndProcessFiles() {
        if (!schedulerEnabled) {
            logger.debug("定时任务已禁用，跳过文件扫描和处理");
            return;
        }
        
        logger.info("开始执行文件扫描和处理任务");
        
        try {
            // 1. 获取所有启用的配置
            var configResult = fileConfigService.findAllEnabled();
            if (configResult.getCode() != 200 || configResult.getData() == null) {
                logger.warn("获取启用配置失败: {}", configResult.getMessage());
                return;
            }
            
            List<FileConfig> enabledConfigs = configResult.getData();
            if (enabledConfigs.isEmpty()) {
                logger.info("没有启用的配置，跳过文件扫描");
                return;
            }
            
            logger.info("找到{}个启用的配置", enabledConfigs.size());
            
            // 2. 扫描文件
            List<FileRecord> newRecords = fileScanService.batchScanFiles(enabledConfigs);
            
            if (newRecords.isEmpty()) {
                logger.info("没有发现新文件或变更文件");
            } else {
                // 3. 分批处理文件
                processBatch(newRecords);
            }
            
            logger.info("文件扫描和处理任务完成");
            
        } catch (Exception e) {
            logger.error("文件扫描和处理任务执行失败", e);
        }
    }
    
    /**
     * 重试失败文件的任务
     * 每30分钟执行一次
     */
    @Scheduled(fixedRate = 1800000) // 30分钟 = 1800000毫秒
    public void retryFailedFiles() {
        if (!schedulerEnabled) {
            logger.debug("定时任务已禁用，跳过失败文件重试");
            return;
        }
        
        logger.info("开始执行失败文件重试任务");
        
        try {
            int retryCount = fileProcessService.retryFailedFiles(maxRetryCount);
            logger.info("失败文件重试任务完成，重新处理了{}个文件", retryCount);
            
        } catch (Exception e) {
            logger.error("失败文件重试任务执行失败", e);
        }
    }
    
    /**
     * 统计信息输出任务
     * 每小时执行一次
     */
    @Scheduled(fixedRate = 3600000) // 1小时 = 3600000毫秒
    public void outputStatistics() {
        if (!schedulerEnabled) {
            return;
        }
        
        try {
            Map<String, Object> statistics = fileProcessService.getProcessStatistics();
            
            logger.info("=== 文件处理统计信息 ===");
            statistics.forEach((status, count) -> {
                logger.info("状态: {} - 数量: {}", status, count);
            });
            logger.info("========================");
            
        } catch (Exception e) {
            logger.error("输出统计信息失败", e);
        }
    }
    
    /**
     * 分批处理文件记录
     * @param records 文件记录列表
     */
    private void processBatch(List<FileRecord> records) {
        logger.info("开始分批处理{}个文件记录，批大小: {}", records.size(), batchSize);
        
        int totalProcessed = 0;
        int totalBatches = (int) Math.ceil((double) records.size() / batchSize);
        
        for (int i = 0; i < records.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, records.size());
            List<FileRecord> batch = records.subList(i, endIndex);
            
            int batchNumber = (i / batchSize) + 1;
            logger.info("处理第{}/{}批，包含{}个文件", batchNumber, totalBatches, batch.size());
            
            try {
                int processedCount = fileProcessService.batchProcessFiles(batch);
                totalProcessed += processedCount;
                
                logger.info("第{}批处理完成，成功处理{}个文件", batchNumber, processedCount);
                
                // 批次间短暂休息，避免系统负载过高
                if (batchNumber < totalBatches) {
                    Thread.sleep(1000); // 休息1秒
                }
                
            } catch (Exception e) {
                logger.error("第{}批处理失败", batchNumber, e);
            }
        }
        
        logger.info("分批处理完成，总共成功处理{}个文件", totalProcessed);
    }
    
    /**
     * 手动触发文件扫描和处理
     * 提供给外部调用的接口
     */
    public void triggerScanAndProcess() {
        logger.info("手动触发文件扫描和处理任务");
        scanAndProcessFiles();
    }
    
    /**
     * 手动触发失败文件重试
     * 提供给外部调用的接口
     */
    public void triggerRetryFailed() {
        logger.info("手动触发失败文件重试任务");
        retryFailedFiles();
    }
    
    /**
     * 获取调度器状态
     * @return 调度器状态信息
     */
    public Map<String, Object> getSchedulerStatus() {
        Map<String, Object> status = new java.util.HashMap<>();
        status.put("enabled", schedulerEnabled);
        status.put("maxRetryCount", maxRetryCount);
        status.put("batchSize", batchSize);
        
        // 获取处理统计信息
        Map<String, Object> statistics = fileProcessService.getProcessStatistics();
        status.put("statistics", statistics);
        
        return status;
    }
    
    /**
     * 设置调度器启用状态
     * @param enabled 是否启用
     */
    public void setSchedulerEnabled(boolean enabled) {
        this.schedulerEnabled = enabled;
        logger.info("调度器状态已更新: {}", enabled ? "启用" : "禁用");
    }
}