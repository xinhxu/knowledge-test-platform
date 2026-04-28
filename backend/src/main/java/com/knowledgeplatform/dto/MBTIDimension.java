package com.knowledgeplatform.dto;

/**
 * MBTI维度枚举
 * 定义MBTI四个维度的类型
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public enum MBTIDimension {

    /**
     * 外向/内向维度
     */
    EXTRAVERSION("E", "外向", "Extraversion", "倾向于从外部世界获得能量，喜欢社交互动"),
    INTROVERSION("I", "内向", "Introversion", "倾向于从内部世界获得能量，喜欢独处思考"),

    /**
     * 感觉/直觉维度
     */
    SENSING("S", "感觉", "Sensing", "关注具体事实和细节，注重现实和实际"),
    INTUITION("N", "直觉", "Intuition", "关注抽象概念和可能性，注重未来和创新"),

    /**
     * 思考/情感维度
     */
    THINKING("T", "思考", "Thinking", "基于逻辑和分析做决策，注重客观标准"),
    FEELING("F", "情感", "Feeling", "基于价值观和情感做决策，注重人际关系"),

    /**
     * 判断/感知维度
     */
    JUDGING("J", "判断", "Judging", "喜欢计划和组织，注重结果和确定性"),
    PERCEIVING("P", "感知", "Perceiving", "喜欢灵活和开放，注重过程和可能性");

    private final String code;
    private final String chineseName;
    private final String englishName;
    private final String description;

    MBTIDimension(String code, String chineseName, String englishName, String description) {
        this.code = code;
        this.chineseName = chineseName;
        this.englishName = englishName;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getChineseName() {
        return chineseName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取维度
     */
    public static MBTIDimension fromCode(String code) {
        for (MBTIDimension dimension : values()) {
            if (dimension.getCode().equalsIgnoreCase(code)) {
                return dimension;
            }
        }
        throw new IllegalArgumentException("无效的MBTI维度代码: " + code);
    }

    /**
     * 获取维度的对立类型
     */
    public MBTIDimension getOpposite() {
        switch (this) {
            case EXTRAVERSION:
                return INTROVERSION;
            case INTROVERSION:
                return EXTRAVERSION;
            case SENSING:
                return INTUITION;
            case INTUITION:
                return SENSING;
            case THINKING:
                return FEELING;
            case FEELING:
                return THINKING;
            case JUDGING:
                return PERCEIVING;
            case PERCEIVING:
                return JUDGING;
            default:
                throw new IllegalStateException("未知维度: " + this);
        }
    }
}