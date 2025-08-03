package com.fileparser.scheduler.service;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.entity.FileRecord;
import com.fileparser.common.enums.ParseStatus;
import com.fileparser.core.repository.FileRecordRepository;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * 文件扫描服务
 * 负责扫描配置的文件路径，发现新文件和变更文件
 */
@Service
public class FileScanService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileScanService.class);
    
    @Autowired
    private FileRecordRepository fileRecordRepository;
    
    /**
     * 扫描指定配置的文件路径
     * @param fileConfig 文件配置
     * @return 需要处理的文件记录列表
     */
    public List<FileRecord> scanFiles(FileConfig fileConfig) {
        logger.info("开始扫描文件路径: {}", fileConfig.getFilePath());
        
        List<FileRecord> newRecords = new ArrayList<>();
        File path = new File(fileConfig.getFilePath());
        
        try {
            if (!path.exists()) {
                logger.warn("文件路径不存在: {}", fileConfig.getFilePath());
                return newRecords;
            }
            
            if (path.isFile()) {
                // 单个文件
                FileRecord record = processFile(path, fileConfig);
                if (record != null) {
                    newRecords.add(record);
                }
            } else if (path.isDirectory()) {
                // 目录，递归扫描
                newRecords.addAll(scanDirectory(path, fileConfig));
            }
            
            logger.info("文件扫描完成: {}, 发现{}个新文件", fileConfig.getFilePath(), newRecords.size());
            
        } catch (Exception e) {
            logger.error("扫描文件路径失败: {}", fileConfig.getFilePath(), e);
        }
        
        return newRecords;
    }
    
    /**
     * 扫描目录中的所有文件
     * @param directory 目录
     * @param fileConfig 文件配置
     * @return 文件记录列表
     */
    private List<FileRecord> scanDirectory(File directory, FileConfig fileConfig) {
        List<FileRecord> records = new ArrayList<>();
        
        try {
            // 使用Apache Commons IO递归获取所有文件
            Collection<File> files = FileUtils.listFiles(directory, null, true);
            
            logger.debug("目录{}中共发现{}个文件", directory.getAbsolutePath(), files.size());
            
            for (File file : files) {
                try {
                    FileRecord record = processFile(file, fileConfig);
                    if (record != null) {
                        records.add(record);
                    }
                } catch (Exception e) {
                    logger.error("处理文件失败: {}", file.getAbsolutePath(), e);
                }
            }
            
        } catch (Exception e) {
            logger.error("扫描目录失败: {}", directory.getAbsolutePath(), e);
        }
        
        return records;
    }
    
    /**
     * 处理单个文件，检查是否需要创建新记录
     * @param file 文件
     * @param fileConfig 文件配置
     * @return 文件记录（如果需要处理）
     */
    private FileRecord processFile(File file, FileConfig fileConfig) {
        try {
            // 跳过隐藏文件和系统文件
            if (file.isHidden() || file.getName().startsWith(".")) {
                return null;
            }
            
            // 跳过过大的文件（超过100MB）
            long maxFileSize = 100 * 1024 * 1024; // 100MB
            if (file.length() > maxFileSize) {
                logger.warn("跳过过大文件: {} ({}MB)", file.getAbsolutePath(), file.length() / 1024 / 1024);
                return null;
            }
            
            String fullPath = file.getAbsolutePath();
            
            // 检查文件是否已存在记录
            FileRecord existingRecord = fileRecordRepository.findByFullPath(fullPath);
            
            // 计算文件MD5
            String fileMd5 = calculateFileMd5(file);
            
            if (existingRecord != null) {
                // 文件已存在记录，检查是否有变化
                if (fileMd5.equals(existingRecord.getFileMd5())) {
                    // 文件未变化，跳过
                    return null;
                } else {
                    // 文件有变化，更新记录状态为待解析
                    logger.info("检测到文件变化: {}", fullPath);
                    existingRecord.setFileMd5(fileMd5);
                    existingRecord.setFileSize(file.length());
                    existingRecord.setFileModifyTime(getFileModifyTime(file));
                    existingRecord.setParseStatus(ParseStatus.PENDING.getCode());
                    existingRecord.setUpdateTime(LocalDateTime.now());
                    existingRecord.setRetryCount(0); // 重置重试次数
                    existingRecord.setErrorMessage(null); // 清除错误信息
                    
                    fileRecordRepository.updateById(existingRecord);
                    return existingRecord;
                }
            } else {
                // 新文件，创建记录
                logger.debug("发现新文件: {}", fullPath);
                FileRecord newRecord = createFileRecord(file, fileConfig, fileMd5);
                fileRecordRepository.insert(newRecord);
                return newRecord;
            }
            
        } catch (Exception e) {
            logger.error("处理文件失败: {}", file.getAbsolutePath(), e);
        }
        
        return null;
    }
    
    /**
     * 创建文件记录
     * @param file 文件
     * @param fileConfig 文件配置
     * @param fileMd5 文件MD5值
     * @return 文件记录
     */
    private FileRecord createFileRecord(File file, FileConfig fileConfig, String fileMd5) {
        FileRecord record = new FileRecord();
        record.setConfigId(fileConfig.getId());
        record.setFullPath(file.getAbsolutePath());
        record.setFileName(file.getName());
        record.setFileSize(file.length());
        record.setFileModifyTime(getFileModifyTime(file));
        record.setFileMd5(fileMd5);
        record.setParseStatus(ParseStatus.PENDING.getCode());
        record.setRetryCount(0);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        return record;
    }
    
    /**
     * 计算文件MD5值
     * @param file 文件
     * @return MD5值
     * @throws IOException IO异常
     */
    private String calculateFileMd5(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return DigestUtils.md5Hex(fis);
        }
    }
    
    /**
     * 获取文件最后修改时间
     * @param file 文件
     * @return 最后修改时间
     */
    private LocalDateTime getFileModifyTime(File file) {
        try {
            Path path = Paths.get(file.getAbsolutePath());
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            return LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(), ZoneId.systemDefault());
        } catch (IOException e) {
            logger.warn("获取文件修改时间失败: {}", file.getAbsolutePath(), e);
            return LocalDateTime.now();
        }
    }
    
    /**
     * 批量扫描多个配置的文件
     * @param fileConfigs 文件配置列表
     * @return 所有需要处理的文件记录
     */
    public List<FileRecord> batchScanFiles(List<FileConfig> fileConfigs) {
        List<FileRecord> allRecords = new ArrayList<>();
        
        for (FileConfig config : fileConfigs) {
            try {
                List<FileRecord> records = scanFiles(config);
                allRecords.addAll(records);
            } catch (Exception e) {
                logger.error("扫描配置失败: {}", config.getFilePath(), e);
            }
        }
        
        logger.info("批量扫描完成，共发现{}个需要处理的文件", allRecords.size());
        return allRecords;
    }
}