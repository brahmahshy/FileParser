package com.fileparser.core.service.impl;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.enums.RuleType;
import com.fileparser.common.result.Result;
import com.fileparser.core.factory.FileProcessorFactory;
import com.fileparser.core.repository.FileConfigRepository;
import com.fileparser.core.repository.FileRecordRepository;
import com.fileparser.core.service.FileConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件配置服务实现类
 */
@Service
@Transactional
public class FileConfigServiceImpl implements FileConfigService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileConfigServiceImpl.class);
    
    @Autowired
    private FileConfigRepository fileConfigRepository;
    
    @Autowired
    private FileRecordRepository fileRecordRepository;
    
    @Autowired
    private FileProcessorFactory fileProcessorFactory;
    
    @Override
    @Transactional(readOnly = true)
    public Result<List<FileConfig>> findAll() {
        try {
            List<FileConfig> configs = fileConfigRepository.selectList();
            logger.info("查询所有配置成功，共{}条记录", configs.size());
            return Result.success(configs);
        } catch (Exception e) {
            logger.error("查询所有配置失败", e);
            return Result.error("查询配置失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Result<List<FileConfig>> findAllEnabled() {
        try {
            List<FileConfig> configs = fileConfigRepository.findAllEnabled();
            logger.info("查询启用配置成功，共{}条记录", configs.size());
            return Result.success(configs);
        } catch (Exception e) {
            logger.error("查询启用配置失败", e);
            return Result.error("查询启用配置失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Result<FileConfig> findById(Long id) {
        try {
            if (id == null) {
                return Result.badRequest("配置ID不能为空");
            }
            
            FileConfig config = fileConfigRepository.selectById(id);
            if (config == null) {
                return Result.error("配置不存在");
            }
            
            logger.info("查询配置成功: ID={}", id);
            return Result.success(config);
        } catch (Exception e) {
            logger.error("查询配置失败: ID={}", id, e);
            return Result.error("查询配置失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<FileConfig> create(FileConfig fileConfig) {
        try {
            // 验证配置
            Result<Void> validateResult = validateConfig(fileConfig);
            if (validateResult.getCode() != 200) {
                return Result.error(validateResult.getCode(), validateResult.getMessage());
            }
            
            // 检查文件路径是否已存在
            List<FileConfig> existingConfigs = fileConfigRepository.findByFilePath(fileConfig.getFilePath());
            if (!existingConfigs.isEmpty()) {
                return Result.error("文件路径已存在配置");
            }
            
            // 设置创建时间
            fileConfig.setCreateTime(LocalDateTime.now());
            fileConfig.setUpdateTime(LocalDateTime.now());
            
            // 保存配置
            fileConfigRepository.insert(fileConfig);
            
            logger.info("创建配置成功: {}", fileConfig.getFilePath());
            return Result.success("配置创建成功", fileConfig);
            
        } catch (Exception e) {
            logger.error("创建配置失败", e);
            return Result.error("创建配置失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<FileConfig> update(Long id, FileConfig fileConfig) {
        try {
            if (id == null) {
                return Result.badRequest("配置ID不能为空");
            }
            
            // 检查配置是否存在
            FileConfig existingConfig = fileConfigRepository.selectById(id);
            if (existingConfig == null) {
                return Result.error("配置不存在");
            }
            
            // 验证配置
            Result<Void> validateResult = validateConfig(fileConfig);
            if (validateResult.getCode() != 200) {
                return Result.error(validateResult.getCode(), validateResult.getMessage());
            }
            
            // 检查文件路径是否与其他配置冲突
            int conflictCount = fileConfigRepository.countByFilePathExcludeId(fileConfig.getFilePath(), id);
            if (conflictCount > 0) {
                return Result.error("文件路径与其他配置冲突");
            }
            
            // 更新配置
            fileConfig.setId(id);
            fileConfig.setUpdateTime(LocalDateTime.now());
            fileConfig.setCreateTime(existingConfig.getCreateTime()); // 保持原创建时间
            
            fileConfigRepository.updateById(fileConfig);
            
            logger.info("更新配置成功: ID={}", id);
            return Result.success("配置更新成功", fileConfig);
            
        } catch (Exception e) {
            logger.error("更新配置失败: ID={}", id, e);
            return Result.error("更新配置失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> delete(Long id) {
        try {
            if (id == null) {
                return Result.badRequest("配置ID不能为空");
            }
            
            // 检查配置是否存在
            FileConfig existingConfig = fileConfigRepository.selectById(id);
            if (existingConfig == null) {
                return Result.error("配置不存在");
            }
            
            // 删除相关的文件记录
            int deletedRecords = fileRecordRepository.deleteByConfigId(id);
            logger.info("删除配置相关文件记录{}条", deletedRecords);
            
            // 删除配置
            fileConfigRepository.deleteById(id);
            
            logger.info("删除配置成功: ID={}", id);
            return Result.success("配置删除成功");
            
        } catch (Exception e) {
            logger.error("删除配置失败: ID={}", id, e);
            return Result.error("删除配置失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> updateEnabled(Long id, Boolean enabled) {
        try {
            if (id == null) {
                return Result.badRequest("配置ID不能为空");
            }
            
            if (enabled == null) {
                return Result.badRequest("启用状态不能为空");
            }
            
            // 检查配置是否存在
            FileConfig existingConfig = fileConfigRepository.selectById(id);
            if (existingConfig == null) {
                return Result.error("配置不存在");
            }
            
            // 更新启用状态
            existingConfig.setEnabled(enabled);
            existingConfig.setUpdateTime(LocalDateTime.now());
            fileConfigRepository.updateById(existingConfig);
            
            logger.info("更新配置启用状态成功: ID={}, enabled={}", id, enabled);
            return Result.success(enabled ? "配置已启用" : "配置已禁用");
            
        } catch (Exception e) {
            logger.error("更新配置启用状态失败: ID={}", id, e);
            return Result.error("更新启用状态失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> validateConfig(FileConfig fileConfig) {
        if (fileConfig == null) {
            return Result.badRequest("配置信息不能为空");
        }
        
        // 验证文件路径
        if (!StringUtils.hasText(fileConfig.getFilePath())) {
            return Result.badRequest("文件路径不能为空");
        }
        
        // 验证文件路径是否存在
        File file = new File(fileConfig.getFilePath());
        if (!file.exists()) {
            return Result.badRequest("文件路径不存在: " + fileConfig.getFilePath());
        }
        
        // 验证规则类型
        if (!StringUtils.hasText(fileConfig.getRuleType())) {
            return Result.badRequest("解析规则类型不能为空");
        }
        
        RuleType ruleType = RuleType.fromCode(fileConfig.getRuleType());
        if (ruleType == null) {
            return Result.badRequest("无效的解析规则类型: " + fileConfig.getRuleType());
        }
        
        // 验证规则内容
        if (!StringUtils.hasText(fileConfig.getRuleContent())) {
            return Result.badRequest("解析规则内容不能为空");
        }
        
        // 根据规则类型验证规则内容
        if (ruleType == RuleType.HANDLER) {
            // 验证处理器是否存在
            if (!fileProcessorFactory.hasSpecialProcessor(fileConfig.getRuleContent())) {
                return Result.badRequest("指定的处理器不存在: " + fileConfig.getRuleContent());
            }
        }
        
        return Result.success();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Result<String[]> getAvailableProcessors() {
        try {
            String[] processors = fileProcessorFactory.getSpecialProcessorNames();
            logger.info("获取可用处理器成功，共{}个", processors.length);
            return Result.success(processors);
        } catch (Exception e) {
            logger.error("获取可用处理器失败", e);
            return Result.error("获取可用处理器失败: " + e.getMessage());
        }
    }
}