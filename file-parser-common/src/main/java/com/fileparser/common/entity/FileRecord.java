package com.fileparser.common.entity;

import com.tangzc.mpe.annotation.Table;
import com.tangzc.mpe.base.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * 文件记录实体类
 * 用于记录文件的解析状态和结果
 */
@Table("file_record")
public class FileRecord extends BaseEntity {
    
    /**
     * 配置ID，关联file_config表
     */
    private Long configId;
    
    /**
     * 文件完整路径
     */
    private String fullPath;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件最后修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fileModifyTime;
    
    /**
     * 文件MD5值，用于检测文件变化
     */
    private String fileMd5;
    
    /**
     * 解析状态：PENDING-待解析，PROCESSING-解析中，SUCCESS-成功，FAILED-失败
     */
    private String parseStatus;
    
    /**
     * 解析开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime parseStartTime;
    
    /**
     * 解析结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime parseEndTime;
    
    /**
     * 解析耗时（毫秒）
     */
    private Long parseDuration;
    
    /**
     * 解析结果数据（JSON格式）
     */
    private String parseResult;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 重试次数
     */
    private Integer retryCount = 0;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    // Getters and Setters
    public Long getConfigId() {
        return configId;
    }
    
    public void setConfigId(Long configId) {
        this.configId = configId;
    }
    
    public String getFullPath() {
        return fullPath;
    }
    
    public void setFullPath(String fullPath) {
        this.fullPath = fullPath;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public LocalDateTime getFileModifyTime() {
        return fileModifyTime;
    }
    
    public void setFileModifyTime(LocalDateTime fileModifyTime) {
        this.fileModifyTime = fileModifyTime;
    }
    
    public String getFileMd5() {
        return fileMd5;
    }
    
    public void setFileMd5(String fileMd5) {
        this.fileMd5 = fileMd5;
    }
    
    public String getParseStatus() {
        return parseStatus;
    }
    
    public void setParseStatus(String parseStatus) {
        this.parseStatus = parseStatus;
    }
    
    public LocalDateTime getParseStartTime() {
        return parseStartTime;
    }
    
    public void setParseStartTime(LocalDateTime parseStartTime) {
        this.parseStartTime = parseStartTime;
    }
    
    public LocalDateTime getParseEndTime() {
        return parseEndTime;
    }
    
    public void setParseEndTime(LocalDateTime parseEndTime) {
        this.parseEndTime = parseEndTime;
    }
    
    public Long getParseDuration() {
        return parseDuration;
    }
    
    public void setParseDuration(Long parseDuration) {
        this.parseDuration = parseDuration;
    }
    
    public String getParseResult() {
        return parseResult;
    }
    
    public void setParseResult(String parseResult) {
        this.parseResult = parseResult;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}