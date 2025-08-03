package com.fileparser.core.processor.impl;

import com.fileparser.common.entity.FileRecord;
import com.fileparser.core.processor.AbstractFileProcessor;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CSV文件默认处理器
 * 负责解析CSV格式的文件
 */
@Component
public class CsvFileProcessor extends AbstractFileProcessor<Map<String, Object>> {
    
    private static final Logger logger = LoggerFactory.getLogger(CsvFileProcessor.class);
    
    @Override
    protected Map<String, Object> parse(File file, FileRecord fileRecord) throws Exception {
        logger.info("开始解析CSV文件: {}", file.getName());
        
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> records = new ArrayList<>();
        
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
            
            // 解析数据行
            for (int i = 1; i < allData.size(); i++) {
                String[] row = allData.get(i);
                Map<String, String> record = new HashMap<>();
                
                for (int j = 0; j < headers.length && j < row.length; j++) {
                    record.put(headers[j].trim(), row[j].trim());
                }
                
                records.add(record);
            }
            
            result.put("headers", headers);
            result.put("records", records);
            result.put("totalCount", records.size());
            
            logger.info("CSV文件解析完成: {}, 共{}条记录", file.getName(), records.size());
            
        } catch (IOException | CsvException e) {
            logger.error("CSV文件解析失败: {}", file.getName(), e);
            throw new Exception("CSV文件解析失败: " + e.getMessage(), e);
        }
        
        return result;
    }
    
    @Override
    protected void beforeParse(File file, FileRecord fileRecord) {
        super.beforeParse(file, fileRecord);
        logger.debug("CSV文件解析前检查: 文件大小{}字节", file.length());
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
                
                logger.debug("CSV解析结果已保存到文件记录");
            } catch (Exception e) {
                logger.error("保存CSV解析结果失败", e);
            }
        }
    }
    
    @Override
    public String[] getSupportedFileTypes() {
        return new String[]{"csv", "tsv"};
    }
    
    @Override
    public String getProcessorName() {
        return "CsvFileProcessor";
    }
    
    @Override
    public boolean isDefaultProcessor() {
        return true;
    }
}