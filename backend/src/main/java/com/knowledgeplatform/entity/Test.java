package com.knowledgeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.annotation.FieldFill;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 测试表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tests")
public class Test implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 测试名称
     */
    @NotBlank(message = "测试名称不能为空")
    @Size(max = 100, message = "测试名称长度不能超过100个字符")
    @TableField("name")
    private String name;

    /**
     * 测试描述
     */
    @TableField("description")
    private String description;

    /**
     * 测试类型
     */
    @NotNull(message = "测试类型不能为空")
    @TableField("type")
    private TestType type;

    /**
     * 测试状态
     */
    @TableField("status")
    private TestStatus status = TestStatus.DRAFT;

    /**
     * 测试价格
     */
    @DecimalMin(value = "0.00", message = "测试价格不能小于0")
    @TableField("price")
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 测试时长(分钟)
     */
    @TableField("duration")
    private Integer duration = 30;

    /**
     * 题目数量
     */
    @TableField("question_count")
    private Integer questionCount = 0;

    /**
     * 及格分数
     */
    @TableField("pass_score")
    private Integer passScore = 60;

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
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy = "system";

    /**
     * 更新人
     */
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy = "system";

    /**
     * 非数据库字段：关联的题目列表
     */
    @TableField(exist = false)
    private java.util.List<Question> questions;

    /**
     * 测试类型枚举
     */
    public enum TestType {
        MBTI,        // MBTI性格测试
        PERSONALITY, // 性格测试
        CAREER,      // 职业测试
        KNOWLEDGE    // 知识测试
    }

    /**
     * 测试状态枚举
     */
    public enum TestStatus {
        DRAFT,      // 草稿
        PUBLISHED,  // 已发布
        ARCHIVED    // 已归档
    }
}