package com.knowledgeplatform.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * MBTI测试结果DTO
 * 包含MBTI测试的完整结果信息
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public class MBTIResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * MBTI人格类型 (如：INTJ, ENFP等)
     */
    private String personalityType;

    /**
     * 维度得分映射 (E/I, S/N, T/F, J/P的得分)
     */
    private Map<MBTIDimension, Integer> dimensionScores;

    /**
     * 维度百分比 (各维度的倾向程度百分比)
     */
    private Map<MBTIDimension, BigDecimal> dimensionPercentages;

    /**
     * 性格描述
     */
    private String personalityDescription;

    /**
     * 优势特点
     */
    private String strengths;

    /**
     * 劣势特点
     */
    private String weaknesses;

    /**
     * 职业建议
     */
    private String careerSuggestions;

    /**
     * 发展建议
     */
    private String recommendations;

    /**
     * 详细维度分析
     */
    private Map<String, String> dimensionAnalysis;

    /**
     * 测试总分
     */
    private Integer totalScore;

    /**
     * 测试用时(秒)
     */
    private Integer timeSpent;

    /**
     * 完成时间
     */
    private java.time.LocalDateTime completedAt;

    public MBTIResult() {
    }

    public String getPersonalityType() {
        return personalityType;
    }

    public void setPersonalityType(String personalityType) {
        this.personalityType = personalityType;
    }

    public Map<MBTIDimension, Integer> getDimensionScores() {
        return dimensionScores;
    }

    public void setDimensionScores(Map<MBTIDimension, Integer> dimensionScores) {
        this.dimensionScores = dimensionScores;
    }

    public Map<MBTIDimension, BigDecimal> getDimensionPercentages() {
        return dimensionPercentages;
    }

    public void setDimensionPercentages(Map<MBTIDimension, BigDecimal> dimensionPercentages) {
        this.dimensionPercentages = dimensionPercentages;
    }

    public String getPersonalityDescription() {
        return personalityDescription;
    }

    public void setPersonalityDescription(String personalityDescription) {
        this.personalityDescription = personalityDescription;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getWeaknesses() {
        return weaknesses;
    }

    public void setWeaknesses(String weaknesses) {
        this.weaknesses = weaknesses;
    }

    public String getCareerSuggestions() {
        return careerSuggestions;
    }

    public void setCareerSuggestions(String careerSuggestions) {
        this.careerSuggestions = careerSuggestions;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public Map<String, String> getDimensionAnalysis() {
        return dimensionAnalysis;
    }

    public void setDimensionAnalysis(Map<String, String> dimensionAnalysis) {
        this.dimensionAnalysis = dimensionAnalysis;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getTimeSpent() {
        return timeSpent;
    }

    public void setTimeSpent(Integer timeSpent) {
        this.timeSpent = timeSpent;
    }

    public java.time.LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(java.time.LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * 获取维度得分(指定维度)
     */
    public Integer getDimensionScore(MBTIDimension dimension) {
        return dimensionScores != null ? dimensionScores.get(dimension) : 0;
    }

    /**
     * 获取维度百分比(指定维度)
     */
    public BigDecimal getDimensionPercentage(MBTIDimension dimension) {
        return dimensionPercentages != null ? dimensionPercentages.get(dimension) : BigDecimal.ZERO;
    }

    /**
     * 判断指定维度的倾向
     */
    public boolean hasPreference(MBTIDimension dimension) {
        if (dimensionScores == null) return false;

        Integer score = dimensionScores.get(dimension);
        Integer oppositeScore = dimensionScores.get(dimension.getOpposite());

        return score != null && oppositeScore != null && score > oppositeScore;
    }

    @Override
    public String toString() {
        return "MBTIResult{" +
                "personalityType='" + personalityType + '\'' +
                ", totalScore=" + totalScore +
                ", dimensionScores=" + dimensionScores +
                '}';
    }
}