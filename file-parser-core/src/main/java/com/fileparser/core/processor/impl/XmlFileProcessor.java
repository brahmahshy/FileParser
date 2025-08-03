package com.fileparser.core.processor.impl;

import com.fileparser.common.entity.FileRecord;
import com.fileparser.core.processor.AbstractFileProcessor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * XML文件默认处理器
 * 负责解析XML格式的文件
 */
@Component
public class XmlFileProcessor extends AbstractFileProcessor<Map<String, Object>> {
    
    private static final Logger logger = LoggerFactory.getLogger(XmlFileProcessor.class);
    
    private final XmlMapper xmlMapper = new XmlMapper();
    
    @Override
    protected Map<String, Object> parse(File file, FileRecord fileRecord) throws Exception {
        logger.info("开始解析XML文件: {}", file.getName());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 将XML文件解析为JsonNode
            JsonNode rootNode = xmlMapper.readTree(file);
            
            // 转换为Map结构
            @SuppressWarnings("unchecked")
            Map<String, Object> xmlData = xmlMapper.convertValue(rootNode, Map.class);
            
            result.put("rootElement", rootNode.isObject() ? rootNode.fieldNames().next() : "root");
            result.put("data", xmlData);
            result.put("nodeCount", countNodes(rootNode));
            
            logger.info("XML文件解析完成: {}, 共{}个节点", file.getName(), result.get("nodeCount"));
            
        } catch (Exception e) {
            logger.error("XML文件解析失败: {}", file.getName(), e);
            throw new Exception("XML文件解析失败: " + e.getMessage(), e);
        }
        
        return result;
    }
    
    /**
     * 递归计算XML节点数量
     * @param node JSON节点
     * @return 节点总数
     */
    private int countNodes(JsonNode node) {
        if (node == null) {
            return 0;
        }
        
        int count = 1; // 当前节点
        
        if (node.isObject()) {
            // 对象节点，遍历所有字段
            node.fields().forEachRemaining(entry -> {
                // 这里不能直接在lambda中修改外部变量，需要使用其他方式
            });
            
            // 使用传统方式计算子节点
            var fields = node.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                count += countNodes(entry.getValue());
            }
        } else if (node.isArray()) {
            // 数组节点，遍历所有元素
            for (JsonNode arrayElement : node) {
                count += countNodes(arrayElement);
            }
        }
        
        return count;
    }
    
    @Override
    protected void beforeParse(File file, FileRecord fileRecord) {
        super.beforeParse(file, fileRecord);
        logger.debug("XML文件解析前检查: 文件大小{}字节", file.length());
        
        // 检查文件大小，如果过大给出警告
        long fileSizeInMB = file.length() / (1024 * 1024);
        if (fileSizeInMB > 10) {
            logger.warn("XML文件较大({}MB)，解析可能需要较长时间: {}", fileSizeInMB, file.getName());
        }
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
                
                logger.debug("XML解析结果已保存到文件记录");
            } catch (Exception e) {
                logger.error("保存XML解析结果失败", e);
            }
        }
    }
    
    @Override
    protected void handleException(File file, FileRecord fileRecord, Exception exception) {
        super.handleException(file, fileRecord, exception);
        
        // XML特有的异常处理逻辑
        if (exception.getMessage().contains("Unexpected character")) {
            logger.error("XML文件格式错误，可能包含非法字符: {}", file.getName());
        } else if (exception.getMessage().contains("Premature end of file")) {
            logger.error("XML文件不完整，可能被截断: {}", file.getName());
        }
    }
    
    @Override
    public String[] getSupportedFileTypes() {
        return new String[]{"xml", "xsd", "xsl", "xslt"};
    }
    
    @Override
    public String getProcessorName() {
        return "XmlFileProcessor";
    }
    
    @Override
    public boolean isDefaultProcessor() {
        return true;
    }
}