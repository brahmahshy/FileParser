package com.fileparser.core.processor;

import com.fileparser.common.entity.FileRecord;
import com.fileparser.common.enums.ParseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDateTime;

/**
 * 抽象文件处理器
 * 使用模板模式定义文件解析的标准流程
 * @param <T> 解析结果类型
 */
public abstract class AbstractFileProcessor<T> {
    
    private static final Logger logger = LoggerFactory.getLogger(AbstractFileProcessor.class);
    
    /**
     * 模板方法：执行完整的文件解析流程
     * @param file 待解析的文件
     * @param fileRecord 文件记录
     * @return 解析结果
     */
    public final T processFile(File file, FileRecord fileRecord) {
        logger.info("开始处理文件: {}", file.getAbsolutePath());
        
        try {
            // 1. 解析前的预处理
            beforeParse(file, fileRecord);
            
            // 2. 更新解析状态为处理中
            updateParseStatus(fileRecord, ParseStatus.PROCESSING);
            
            // 3. 执行具体的解析逻辑
            T result = parse(file, fileRecord);
            
            // 4. 解析后的后处理
            afterParse(file, fileRecord, result, null);
            
            // 5. 更新解析状态为成功
            updateParseStatus(fileRecord, ParseStatus.SUCCESS);
            
            logger.info("文件处理完成: {}", file.getAbsolutePath());
            return result;
            
        } catch (Exception e) {
            logger.error("文件处理失败: {}", file.getAbsolutePath(), e);
            
            // 处理异常情况
            handleException(file, fileRecord, e);
            
            // 更新解析状态为失败
            updateParseStatus(fileRecord, ParseStatus.FAILED);
            fileRecord.setErrorMessage(e.getMessage());
            
            throw new RuntimeException("文件解析失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 解析前的预处理钩子方法
     * 子类可以重写此方法进行自定义的预处理逻辑
     * @param file 待解析的文件
     * @param fileRecord 文件记录
     */
    protected void beforeParse(File file, FileRecord fileRecord) {
        logger.debug("执行解析前预处理: {}", file.getName());
        fileRecord.setParseStartTime(LocalDateTime.now());
    }
    
    /**
     * 核心解析方法
     * 子类必须实现此方法，定义具体的文件解析逻辑
     * @param file 待解析的文件
     * @param fileRecord 文件记录
     * @return 解析结果
     * @throws Exception 解析异常
     */
    protected abstract T parse(File file, FileRecord fileRecord) throws Exception;
    
    /**
     * 解析后的后处理钩子方法
     * 子类可以重写此方法进行自定义的后处理逻辑
     * @param file 已解析的文件
     * @param fileRecord 文件记录
     * @param result 解析结果
     * @param exception 解析异常（如果有）
     */
    protected void afterParse(File file, FileRecord fileRecord, T result, Exception exception) {
        logger.debug("执行解析后处理: {}", file.getName());
        
        LocalDateTime endTime = LocalDateTime.now();
        fileRecord.setParseEndTime(endTime);
        
        // 计算解析耗时
        if (fileRecord.getParseStartTime() != null) {
            long duration = java.time.Duration.between(
                fileRecord.getParseStartTime(), endTime
            ).toMillis();
            fileRecord.setParseDuration(duration);
        }
    }
    
    /**
     * 异常处理钩子方法
     * 子类可以重写此方法进行自定义的异常处理逻辑
     * @param file 解析失败的文件
     * @param fileRecord 文件记录
     * @param exception 异常信息
     */
    protected void handleException(File file, FileRecord fileRecord, Exception exception) {
        logger.error("处理文件异常: {}, 错误: {}", file.getName(), exception.getMessage());
        
        // 增加重试次数
        int retryCount = fileRecord.getRetryCount() == null ? 0 : fileRecord.getRetryCount();
        fileRecord.setRetryCount(retryCount + 1);
    }
    
    /**
     * 更新解析状态
     * @param fileRecord 文件记录
     * @param status 新状态
     */
    private void updateParseStatus(FileRecord fileRecord, ParseStatus status) {
        fileRecord.setParseStatus(status.getCode());
        fileRecord.setUpdateTime(LocalDateTime.now());
    }
    
    /**
     * 获取处理器支持的文件类型
     * @return 支持的文件扩展名数组
     */
    public abstract String[] getSupportedFileTypes();
    
    /**
     * 获取处理器名称
     * @return 处理器名称
     */
    public abstract String getProcessorName();
    
    /**
     * 判断是否为默认处理器
     * @return true表示是默认处理器，false表示是特殊处理器
     */
    public abstract boolean isDefaultProcessor();
}