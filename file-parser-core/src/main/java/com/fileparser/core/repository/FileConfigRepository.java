package com.fileparser.core.repository;

import com.fileparser.common.entity.FileConfig;
import com.tangzc.mpe.base.repository.BaseRepository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文件配置数据访问接口
 */
@Mapper
public interface FileConfigRepository extends BaseRepository<FileConfig> {
    
    /**
     * 查询所有启用的配置
     * @return 启用的配置列表
     */
    @Select("SELECT * FROM file_config WHERE enabled = 1 ORDER BY create_time DESC")
    List<FileConfig> findAllEnabled();
    
    /**
     * 根据文件路径查询配置
     * @param filePath 文件路径
     * @return 配置列表
     */
    @Select("SELECT * FROM file_config WHERE file_path = #{filePath}")
    List<FileConfig> findByFilePath(@Param("filePath") String filePath);
    
    /**
     * 根据规则类型查询配置
     * @param ruleType 规则类型
     * @return 配置列表
     */
    @Select("SELECT * FROM file_config WHERE rule_type = #{ruleType} AND enabled = 1")
    List<FileConfig> findByRuleType(@Param("ruleType") String ruleType);
    
    /**
     * 根据规则内容查询配置
     * @param ruleContent 规则内容
     * @return 配置列表
     */
    @Select("SELECT * FROM file_config WHERE rule_content = #{ruleContent} AND enabled = 1")
    List<FileConfig> findByRuleContent(@Param("ruleContent") String ruleContent);
    
    /**
     * 检查文件路径是否已存在
     * @param filePath 文件路径
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 存在的记录数
     */
    @Select("SELECT COUNT(*) FROM file_config WHERE file_path = #{filePath} AND id != #{excludeId}")
    int countByFilePathExcludeId(@Param("filePath") String filePath, @Param("excludeId") Long excludeId);
}