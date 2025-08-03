package com.fileparser.core.factory;

import com.fileparser.core.processor.AbstractFileProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件处理器工厂
 * 使用策略模式管理不同类型的文件处理器
 */
@Component
public class FileProcessorFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(FileProcessorFactory.class);
    
    /**
     * 默认处理器映射：文件扩展名 -> 默认处理器
     */
    private final Map<String, AbstractFileProcessor<?>> defaultProcessors = new HashMap<>();
    
    /**
     * 特殊处理器映射：处理器名称 -> 特殊处理器
     */
    private final Map<String, AbstractFileProcessor<?>> specialProcessors = new HashMap<>();
    
    /**
     * 构造函数，自动注入所有文件处理器并进行分类注册
     * @param processors 所有文件处理器实例
     */
    @Autowired
    public FileProcessorFactory(List<AbstractFileProcessor<?>> processors) {
        initializeProcessors(processors);
    }
    
    /**
     * 初始化处理器映射
     * @param processors 所有处理器列表
     */
    private void initializeProcessors(List<AbstractFileProcessor<?>> processors) {
        logger.info("开始初始化文件处理器，共{}个处理器", processors.size());
        
        for (AbstractFileProcessor<?> processor : processors) {
            String processorName = processor.getProcessorName();
            
            if (processor.isDefaultProcessor()) {
                // 注册默认处理器
                registerDefaultProcessor(processor);
            } else {
                // 注册特殊处理器
                specialProcessors.put(processorName, processor);
                logger.info("注册特殊处理器: {}", processorName);
            }
        }
        
        logger.info("文件处理器初始化完成，默认处理器{}个，特殊处理器{}个", 
                   defaultProcessors.size(), specialProcessors.size());
    }
    
    /**
     * 注册默认处理器
     * @param processor 处理器实例
     */
    private void registerDefaultProcessor(AbstractFileProcessor<?> processor) {
        String[] supportedTypes = processor.getSupportedFileTypes();
        String processorName = processor.getProcessorName();
        
        for (String fileType : supportedTypes) {
            String normalizedType = fileType.toLowerCase();
            defaultProcessors.put(normalizedType, processor);
            logger.info("注册默认处理器: {} -> {}", normalizedType, processorName);
        }
    }
    
    /**
     * 根据文件扩展名获取默认处理器
     * @param fileExtension 文件扩展名（如：xml, csv, txt）
     * @return 对应的默认处理器，如果不存在则返回null
     */
    public AbstractFileProcessor<?> getDefaultProcessor(String fileExtension) {
        String normalizedExtension = fileExtension.toLowerCase();
        AbstractFileProcessor<?> processor = defaultProcessors.get(normalizedExtension);
        
        if (processor != null) {
            logger.debug("获取默认处理器: {} -> {}", normalizedExtension, processor.getProcessorName());
        } else {
            logger.warn("未找到文件类型{}的默认处理器", normalizedExtension);
        }
        
        return processor;
    }
    
    /**
     * 根据处理器名称获取特殊处理器
     * @param processorName 处理器名称
     * @return 对应的特殊处理器，如果不存在则返回null
     */
    public AbstractFileProcessor<?> getSpecialProcessor(String processorName) {
        AbstractFileProcessor<?> processor = specialProcessors.get(processorName);
        
        if (processor != null) {
            logger.debug("获取特殊处理器: {}", processorName);
        } else {
            logger.warn("未找到名称为{}的特殊处理器", processorName);
        }
        
        return processor;
    }
    
    /**
     * 获取所有默认处理器支持的文件类型
     * @return 支持的文件类型集合
     */
    public String[] getSupportedFileTypes() {
        return defaultProcessors.keySet().toArray(new String[0]);
    }
    
    /**
     * 获取所有特殊处理器名称
     * @return 特殊处理器名称集合
     */
    public String[] getSpecialProcessorNames() {
        return specialProcessors.keySet().toArray(new String[0]);
    }
    
    /**
     * 检查是否支持指定的文件类型
     * @param fileExtension 文件扩展名
     * @return true表示支持，false表示不支持
     */
    public boolean isSupportedFileType(String fileExtension) {
        return defaultProcessors.containsKey(fileExtension.toLowerCase());
    }
    
    /**
     * 检查是否存在指定名称的特殊处理器
     * @param processorName 处理器名称
     * @return true表示存在，false表示不存在
     */
    public boolean hasSpecialProcessor(String processorName) {
        return specialProcessors.containsKey(processorName);
    }
}