package com.fileparser.common.enums;

/**
 * 解析规则类型枚举
 */
public enum RuleType {
    
    /**
     * 路径模式 - 根据文件扩展名使用默认处理器
     */
    PATH("PATH", "路径模式"),
    
    /**
     * 处理器模式 - 使用指定的特殊处理器
     */
    HANDLER("HANDLER", "处理器模式");
    
    private final String code;
    private final String description;
    
    RuleType(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 获取枚举代码
     * @return 枚举代码
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取枚举描述
     * @return 枚举描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据代码获取枚举
     * @param code 枚举代码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static RuleType fromCode(String code) {
        for (RuleType ruleType : values()) {
            if (ruleType.getCode().equals(code)) {
                return ruleType;
            }
        }
        return null;
    }
}