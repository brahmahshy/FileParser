package com.fileparser.web.dto;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.enums.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 文件配置数据传输对象
 * 用于前端表单数据绑定和验证
 */
public class FileConfigDTO {
    
    private Long id;
    
    @NotBlank(message = "文件路径不能为空")
    @Size(max = 500, message = "文件路径长度不能超过500个字符")
    private String filePath;
    
    @NotBlank(message = "规则类型不能为空")
    private String ruleType;
    
    @NotBlank(message = "规则内容不能为空")
    @Size(max = 200, message = "规则内容长度不能超过200个字符")
    private String ruleContent;
    
    @NotNull(message = "启用状态不能为空")
    private Boolean enabled = true;
    
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
    
    public FileConfigDTO() {
    }
    
    public FileConfigDTO(FileConfig config) {
        this.id = config.getId();
        this.filePath = config.getFilePath();
        this.ruleType = config.getRuleType().name();
        this.ruleContent = config.getRuleContent();
        this.enabled = config.getEnabled();
        this.remark = config.getRemark();
    }
    
    /**
     * 转换为实体对象
     */
    public FileConfig toEntity() {
        FileConfig config = new FileConfig();
        config.setId(this.id);
        config.setFilePath(this.filePath);
        config.setRuleType(RuleType.valueOf(this.ruleType));
        config.setRuleContent(this.ruleContent);
        config.setEnabled(this.enabled);
        config.setRemark(this.remark);
        return config;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }
    
    public String getRuleContent() {
        return ruleContent;
    }
    
    public void setRuleContent(String ruleContent) {
        this.ruleContent = ruleContent;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    /**
     * 获取规则类型的显示名称
     */
    public String getRuleTypeDisplay() {
        if (ruleType == null) {
            return "";
        }
        
        switch (ruleType) {
            case "PATH":
                return "文件路径";
            case "HANDLER":
                return "特殊处理器";
            default:
                return ruleType;
        }
    }
    
    /**
     * 获取启用状态的显示名称
     */
    public String getEnabledDisplay() {
        return enabled != null && enabled ? "启用" : "禁用";
    }
    
    /**
     * 判断是否为新增模式
     */
    public boolean isNew() {
        return id == null;
    }
    
    /**
     * 判断是否为路径规则类型
     */
    public boolean isPathRule() {
        return "PATH".equals(ruleType);
    }
    
    /**
     * 判断是否为处理器规则类型
     */
    public boolean isHandlerRule() {
        return "HANDLER".equals(ruleType);
    }
    
    @Override
    public String toString() {
        return "FileConfigDTO{" +
                "id=" + id +
                ", filePath='" + filePath + '\'' +
                ", ruleType='" + ruleType + '\'' +
                ", ruleContent='" + ruleContent + '\'' +
                ", enabled=" + enabled +
                ", remark='" + remark + '\'' +
                '}';
    }
}