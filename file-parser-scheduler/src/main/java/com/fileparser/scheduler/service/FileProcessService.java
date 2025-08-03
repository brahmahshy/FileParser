package com.fileparser.scheduler.service;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.entity.FileRecord;
import com.fileparser.common.enums.ParseStatus;
import com.fileparser.common.enums.RuleType;
import com.fileparser.core.factory.FileProcessorFactory;
import com.fileparser.core.processor.AbstractFileProcessor;
import com.fileparser.core.repository.FileConfigRepository;
import com.fileparser.core.repository.FileRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 文件处理服务
 * 负责调用相应的处理器解析文件
 */
@Service
public class FileProcessService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileProcessService.class);
    
    @Autowired
    private FileProcessorFactory fileProcessorFactory;
    
    @Autowired
    private FileConfigRepository fileConfigRepository;
    
    @Autowired
    private FileRecordRepository fileRecordRepository;
    
    /**
     * 处理单个文件记录
     * @param fileRecord 文件记录
     * @return 处理结果
     */
    public boolean processFile(FileRecord fileRecord) {
        logger.info("开始处理文件: {}", fileRecord.getFullPath());
        
        try {
            // 获取文件配置
            FileConfig fileConfig = fileConfigRepository.selectById(fileRecord.getConfigId());
            if (fileConfig == null) {
                logger.error("文件配置不存在: configId={}", fileRecord.getConfigId());
                updateRecordStatus(fileRecord, ParseStatus.FAILED, "文件配置不存在");
                return false;
            }
            
            // 检查文件是否存在
            File file = new File(fileRecord.getFullPath());
            if (!file.exists()) {
                logger.error("文件不存在: {}", fileRecord.getFullPath());
                updateRecordStatus(fileRecord, ParseStatus.FAILED, "文件不存在");
                return false;
            }
            
            // 获取处理器
            AbstractFileProcessor<?> processor = getProcessor(fileConfig, file);
            if (processor == null) {
                logger.error("未找到合适的处理器: {}", fileRecord.getFullPath());
                updateRecordStatus(fileRecord, ParseStatus.FAILED, "未找到合适的处理器");
                return false;
            }
            
            // 更新状态为处理中
            updateRecordStatus(fileRecord, ParseStatus.PROCESSING, null);
            
            // 执行处理
            Object result = processor.processFile(file, fileRecord);
            
            // 更新记录
            fileRecordRepository.updateById(fileRecord);
            
            logger.info("文件处理成功: {}", fileRecord.getFullPath());
            return true;
            
        } catch (Exception e) {
            logger.error("文件处理失败: {}", fileRecord.getFullPath(), e);
            updateRecordStatus(fileRecord, ParseStatus.FAILED, e.getMessage());
            return false;
        }
    }
    
    /**
     * 异步处理文件记录
     * @param fileRecord 文件记录
     * @return 异步处理结果
     */
    @Async
    public CompletableFuture<Boolean> processFileAsync(FileRecord fileRecord) {
        boolean result = processFile(fileRecord);
        return CompletableFuture.completedFuture(result);
    }
    
    /**
     * 批量处理文件记录
     * @param fileRecords 文件记录列表
     * @return 处理成功的数量
     */
    public int batchProcessFiles(List<FileRecord> fileRecords) {
        logger.info("开始批量处理文件，共{}个文件", fileRecords.size());
        
        int successCount = 0;
        int failedCount = 0;
        
        for (FileRecord record : fileRecords) {
            try {
                boolean success = processFile(record);
                if (success) {
                    successCount++;
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                logger.error("处理文件记录失败: {}", record.getFullPath(), e);
                failedCount++;
            }
        }
        
        logger.info("批量处理完成，成功{}个，失败{}个", successCount, failedCount);
        return successCount;
    }
    
    /**
     * 异步批量处理文件记录
     * @param fileRecords 文件记录列表
     * @return 异步处理结果
     */
    @Async
    public CompletableFuture<Integer> batchProcessFilesAsync(List<FileRecord> fileRecords) {
        int result = batchProcessFiles(fileRecords);
        return CompletableFuture.completedFuture(result);
    }
    
    /**
     * 根据配置获取合适的处理器
     * @param fileConfig 文件配置
     * @param file 文件
     * @return 文件处理器
     */
    private AbstractFileProcessor<?> getProcessor(FileConfig fileConfig, File file) {
        RuleType ruleType = RuleType.fromCode(fileConfig.getRuleType());
        
        if (ruleType == RuleType.HANDLER) {
            // 使用指定的特殊处理器
            return fileProcessorFactory.getSpecialProcessor(fileConfig.getRuleContent());
        } else if (ruleType == RuleType.PATH) {
            // 根据文件扩展名使用默认处理器
            String fileExtension = getFileExtension(file.getName());
            return fileProcessorFactory.getDefaultProcessor(fileExtension);
        }
        
        return null;
    }
    
    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 文件扩展名（小写，不包含点）
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == fileName.length() - 1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * 更新文件记录状态
     * @param fileRecord 文件记录
     * @param status 新状态
     * @param errorMessage 错误信息
     */
    private void updateRecordStatus(FileRecord fileRecord, ParseStatus status, String errorMessage) {
        fileRecord.setParseStatus(status.getCode());
        fileRecord.setUpdateTime(LocalDateTime.now());
        
        if (errorMessage != null) {
            fileRecord.setErrorMessage(errorMessage);
        }
        
        if (status == ParseStatus.FAILED) {
            // 增加重试次数
            int retryCount = fileRecord.getRetryCount() == null ? 0 : fileRecord.getRetryCount();
            fileRecord.setRetryCount(retryCount + 1);
        }
        
        try {
            fileRecordRepository.updateById(fileRecord);
        } catch (Exception e) {
            logger.error("更新文件记录状态失败: {}", fileRecord.getFullPath(), e);
        }
    }
    
    /**
     * 重新处理失败的文件
     * @param maxRetryCount 最大重试次数
     * @return 重新处理的文件数量
     */
    public int retryFailedFiles(int maxRetryCount) {
        logger.info("开始重新处理失败的文件，最大重试次数: {}", maxRetryCount);
        
        List<FileRecord> failedRecords = fileRecordRepository.findPendingOrFailedRecords();
        
        // 过滤出重试次数未超限的记录
        List<FileRecord> retryableRecords = failedRecords.stream()
                .filter(record -> record.getRetryCount() < maxRetryCount)
                .toList();
        
        logger.info("找到{}个可重试的失败文件", retryableRecords.size());
        
        return batchProcessFiles(retryableRecords);
    }
    
    /**
     * 获取处理统计信息
     * @return 统计信息
     */
    public java.util.Map<String, Object> getProcessStatistics() {
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();
        
        try {
            List<java.util.Map<String, Object>> statusCounts = fileRecordRepository.countByParseStatus();
            
            for (java.util.Map<String, Object> statusCount : statusCounts) {
                String status = (String) statusCount.get("parse_status");
                Object count = statusCount.get("count");
                statistics.put(status, count);
            }
            
            logger.debug("获取处理统计信息: {}", statistics);
            
        } catch (Exception e) {
            logger.error("获取处理统计信息失败", e);
        }
        
        return statistics;
    }
}