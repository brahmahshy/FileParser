package com.fileparser.core.processor.impl;

import com.fileparser.common.entity.FileRecord;
import com.fileparser.core.processor.AbstractFileProcessor;
import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 特殊CSV处理器
 * 提供更高级的CSV解析功能，如数据验证、类型转换等
 */
@Component
public class SpecialCsvProcessor extends AbstractFileProcessor<Map<String, Object>> {
    
    private static final Logger logger = LoggerFactory.getLogger(SpecialCsvProcessor.class);
    
    @Override
    protected Map<String, Object> parse(File file, FileRecord fileRecord) throws Exception {
        logger.info("开始使用特殊处理器解析CSV文件: {}", file.getName());
        
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> records = new ArrayList<>();
        Map<String, String> statistics = new HashMap<>();
        
        try (CSVReader csvReader = new CSVReader(new FileReader(file))) {
            List<String[]> allData = csvReader.readAll();
            
            if (allData.isEmpty()) {
                logger.warn("CSV文件为空: {}", file.getName());
                result.put("records", records);
                result.put("totalCount", 0);
                return result;
            }
            
            // 第一行作为表头
            String[] headers = allData.get(0);
            logger.debug("CSV表头: {}", String.join(", ", headers));
            
            // 统计信息
            int validRows = 0;
            int invalidRows = 0;
            Map<String, Integer> columnStats = new HashMap<>();
            
            // 解析数据行并进行数据验证和类型转换
            for (int i = 1; i < allData.size(); i++) {
                String[] row = allData.get(i);
                
                if (isValidRow(row, headers)) {
                    Map<String, Object> record = processRow(row, headers, columnStats);
                    records.add(record);
                    validRows++;
                } else {
                    invalidRows++;
                    logger.debug("跳过无效行 {}: {}", i + 1, String.join(",", row));
                }
            }
            
            // 构建统计信息
            statistics.put("totalRows", String.valueOf(allData.size() - 1));
            statistics.put("validRows", String.valueOf(validRows));
            statistics.put("invalidRows", String.valueOf(invalidRows));
            statistics.put("validRate", String.format("%.2f%%", (double) validRows / (allData.size() - 1) * 100));
            
            result.put("headers", headers);
            result.put("records", records);
            result.put("totalCount", validRows);
            result.put("statistics", statistics);
            result.put("columnStatistics", columnStats);
            
            logger.info("特殊CSV文件解析完成: {}, 有效记录{}条，无效记录{}条", 
                       file.getName(), validRows, invalidRows);
            
        } catch (Exception e) {
            logger.error("特殊CSV文件解析失败: {}", file.getName(), e);
            throw new Exception("特殊CSV文件解析失败: " + e.getMessage(), e);
        }
        
        return result;
    }
    
    /**
     * 验证行数据是否有效
     * @param row 行数据
     * @param headers 表头
     * @return true表示有效，false表示无效
     */
    private boolean isValidRow(String[] row, String[] headers) {
        // 检查列数是否匹配
        if (row.length != headers.length) {
            return false;
        }
        
        // 检查是否有空值（可根据业务需求调整）
        for (String cell : row) {
            if (cell == null || cell.trim().isEmpty()) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 处理行数据，进行类型转换和统计
     * @param row 行数据
     * @param headers 表头
     * @param columnStats 列统计信息
     * @return 处理后的记录
     */
    private Map<String, Object> processRow(String[] row, String[] headers, Map<String, Integer> columnStats) {
        Map<String, Object> record = new HashMap<>();
        
        for (int j = 0; j < headers.length && j < row.length; j++) {
            String header = headers[j].trim();
            String value = row[j].trim();
            
            // 尝试类型转换
            Object convertedValue = convertValue(value);
            record.put(header, convertedValue);
            
            // 更新列统计
            columnStats.merge(header, 1, Integer::sum);
        }
        
        return record;
    }
    
    /**
     * 尝试将字符串值转换为合适的类型
     * @param value 字符串值
     * @return 转换后的值
     */
    private Object convertValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        // 尝试转换为数字
        try {
            if (value.contains(".")) {
                return Double.parseDouble(value);
            } else {
                return Long.parseLong(value);
            }
        } catch (NumberFormatException e) {
            // 不是数字，继续其他转换
        }
        
        // 尝试转换为布尔值
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        
        // 默认返回字符串
        return value;
    }
    
    @Override
    protected void afterParse(File file, FileRecord fileRecord, Map<String, Object> result, Exception exception) {
        super.afterParse(file, fileRecord, result, exception);
        
        if (result != null && exception == null) {
            // 将解析结果转换为JSON字符串存储
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String jsonResult = mapper.writeValueAsString(result);
                fileRecord.setParseResult(jsonResult);
                
                logger.debug("特殊CSV解析结果已保存到文件记录");
            } catch (Exception e) {
                logger.error("保存特殊CSV解析结果失败", e);
            }
        }
    }
    
    @Override
    public String[] getSupportedFileTypes() {
        return new String[]{"csv"}; // 只支持CSV文件
    }
    
    @Override
    public String getProcessorName() {
        return "SpecialCsvProcessor";
    }
    
    @Override
    public boolean isDefaultProcessor() {
        return false; // 这是一个特殊处理器
    }
}