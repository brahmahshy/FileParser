package com.fileparser.core.repository;

import com.fileparser.common.entity.FileRecord;
import com.tangzc.mpe.base.repository.BaseRepository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文件记录数据访问接口
 */
@Mapper
public interface FileRecordRepository extends BaseRepository<FileRecord> {
    
    /**
     * 根据配置ID查询文件记录
     * @param configId 配置ID
     * @return 文件记录列表
     */
    @Select("SELECT * FROM file_record WHERE config_id = #{configId} ORDER BY create_time DESC")
    List<FileRecord> findByConfigId(@Param("configId") Long configId);
    
    /**
     * 根据文件路径查询记录
     * @param fullPath 文件完整路径
     * @return 文件记录
     */
    @Select("SELECT * FROM file_record WHERE full_path = #{fullPath} ORDER BY create_time DESC LIMIT 1")
    FileRecord findByFullPath(@Param("fullPath") String fullPath);
    
    /**
     * 根据解析状态查询记录
     * @param parseStatus 解析状态
     * @return 文件记录列表
     */
    @Select("SELECT * FROM file_record WHERE parse_status = #{parseStatus} ORDER BY create_time ASC")
    List<FileRecord> findByParseStatus(@Param("parseStatus") String parseStatus);
    
    /**
     * 查询需要重新解析的文件（新增或失败的文件）
     * @return 需要解析的文件记录列表
     */
    @Select("SELECT * FROM file_record WHERE parse_status IN ('PENDING', 'FAILED') AND retry_count < 3 ORDER BY create_time ASC")
    List<FileRecord> findPendingOrFailedRecords();
    
    /**
     * 根据文件MD5查询记录
     * @param fileMd5 文件MD5值
     * @return 文件记录
     */
    @Select("SELECT * FROM file_record WHERE file_md5 = #{fileMd5} ORDER BY create_time DESC LIMIT 1")
    FileRecord findByFileMd5(@Param("fileMd5") String fileMd5);
    
    /**
     * 更新解析状态
     * @param id 记录ID
     * @param parseStatus 新的解析状态
     * @param errorMessage 错误信息（可选）
     * @return 更新的记录数
     */
    @Update("UPDATE file_record SET parse_status = #{parseStatus}, error_message = #{errorMessage}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateParseStatus(@Param("id") Long id, @Param("parseStatus") String parseStatus, @Param("errorMessage") String errorMessage);
    
    /**
     * 批量更新解析状态
     * @param ids 记录ID列表
     * @param parseStatus 新的解析状态
     * @return 更新的记录数
     */
    @Update("<script>" +
            "UPDATE file_record SET parse_status = #{parseStatus}, update_time = CURRENT_TIMESTAMP " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateParseStatus(@Param("ids") List<Long> ids, @Param("parseStatus") String parseStatus);
    
    /**
     * 统计各状态的文件数量
     * @return 状态统计结果
     */
    @Select("SELECT parse_status, COUNT(*) as count FROM file_record GROUP BY parse_status")
    List<java.util.Map<String, Object>> countByParseStatus();
    
    /**
     * 查询解析成功的文件数量
     * @param configId 配置ID（可选）
     * @return 成功解析的文件数量
     */
    @Select("SELECT COUNT(*) FROM file_record WHERE parse_status = 'SUCCESS' " +
            "<if test='configId != null'>AND config_id = #{configId}</if>")
    int countSuccessRecords(@Param("configId") Long configId);
    
    /**
     * 删除指定配置的所有文件记录
     * @param configId 配置ID
     * @return 删除的记录数
     */
    @Update("DELETE FROM file_record WHERE config_id = #{configId}")
    int deleteByConfigId(@Param("configId") Long configId);
}