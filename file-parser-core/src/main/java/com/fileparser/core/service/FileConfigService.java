package com.fileparser.core.service;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.result.Result;

import java.util.List;

/**
 * 文件配置服务接口
 */
public interface FileConfigService {
    
    /**
     * 查询所有配置
     * @return 配置列表
     */
    Result<List<FileConfig>> findAll();
    
    /**
     * 查询所有启用的配置
     * @return 启用的配置列表
     */
    Result<List<FileConfig>> findAllEnabled();
    
    /**
     * 根据ID查询配置
     * @param id 配置ID
     * @return 配置信息
     */
    Result<FileConfig> findById(Long id);
    
    /**
     * 创建新配置
     * @param fileConfig 配置信息
     * @return 创建结果
     */
    Result<FileConfig> create(FileConfig fileConfig);
    
    /**
     * 更新配置
     * @param id 配置ID
     * @param fileConfig 配置信息
     * @return 更新结果
     */
    Result<FileConfig> update(Long id, FileConfig fileConfig);
    
    /**
     * 删除配置
     * @param id 配置ID
     * @return 删除结果
     */
    Result<Void> delete(Long id);
    
    /**
     * 启用/禁用配置
     * @param id 配置ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    Result<Void> updateEnabled(Long id, Boolean enabled);
    
    /**
     * 验证配置是否有效
     * @param fileConfig 配置信息
     * @return 验证结果
     */
    Result<Void> validateConfig(FileConfig fileConfig);
    
    /**
     * 获取所有可用的特殊处理器名称
     * @return 处理器名称列表
     */
    Result<String[]> getAvailableProcessors();
}