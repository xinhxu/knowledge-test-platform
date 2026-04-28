package com.knowledgeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 测试结果表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("results")
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 测试实例ID
     */
    @NotNull(message = "测试实例ID不能为空")
    @TableField("test_instance_id")
    private Long testInstanceId;

    /**
     * 测试ID
     */
    @NotNull(message = "测试ID不能为空")
    @TableField("test_id")
    private Long testId;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Size(max = 100, message = "用户ID长度不能超过100个字符")
    @TableField("user_id")
    private String userId;

    /**
     * 总分
     */
    @TableField("total_score")
    private Integer totalScore = 0;

    /**
     * 满分
     */
    @TableField("max_score")
    private Integer maxScore = 0;

    /**
     * 百分比
     */
    @TableField("percentage")
    private java.math.BigDecimal percentage = java.math.BigDecimal.ZERO;

    /**
     * MBTI类型
     */
    @Size(max = 4, message = "MBTI类型长度不能超过4个字符")
    @TableField("mbti_type")
    private String mbtiType;

    /**
     * MBTI各维度得分
     */
    @TableField("mbti_scores")
    private String mbtiScores;

    /**
     * 性格描述
     */
    @TableField("personality_description")
    private String personalityDescription;

    /**
     * 职业建议
     */
    @TableField("career_suggestions")
    private String careerSuggestions;

    /**
     * 优势
     */
    @TableField("strengths")
    private String strengths;

    /**
     * 劣势
     */
    @TableField("weaknesses")
    private String weaknesses;

    /**
     * 建议
     */
    @TableField("recommendations")
    private String recommendations;

    /**
     * 完成时间
     */
    @NotNull(message = "完成时间不能为空")
    @TableField("completed_at")
    private LocalDateTime completedAt;

    /**
     * 报告URL
     */
    @Size(max = 500, message = "报告URL长度不能超过500个字符")
    @TableField("report_url")
    private String reportUrl;

    /**
     * 分享码
     */
    @Size(max = 50, message = "分享码长度不能超过50个字符")
    @TableField("share_code")
    private String shareCode;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 非数据库字段：关联的测试实例对象
     */
    @TableField(exist = false)
    private TestInstance testInstance;

    /**
     * 非数据库字段：关联的测试对象
     */
    @TableField(exist = false)
    private Test test;

}