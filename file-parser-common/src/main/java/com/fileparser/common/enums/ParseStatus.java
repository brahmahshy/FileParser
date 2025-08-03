package com.fileparser.common.enums;

/**
 * 文件解析状态枚举
 */
public enum ParseStatus {
    
    /**
     * 待解析
     */
    PENDING("PENDING", "待解析"),
    
    /**
     * 解析中
     */
    PROCESSING("PROCESSING", "解析中"),
    
    /**
     * 解析成功
     */
    SUCCESS("SUCCESS", "解析成功"),
    
    /**
     * 解析失败
     */
    FAILED("FAILED", "解析失败");
    
    private final String code;
    private final String description;
    
    ParseStatus(String code, String description) {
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
    public static ParseStatus fromCode(String code) {
        for (ParseStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}