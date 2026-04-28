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
 * 题目表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("questions")
public class Question implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 测试ID
     */
    @NotNull(message = "测试ID不能为空")
    @TableField("test_id")
    private Long testId;

    /**
     * 题目内容
     */
    @NotBlank(message = "题目内容不能为空")
    @TableField("question_text")
    private String questionText;

    /**
     * 题目类型
     */
    @TableField("question_type")
    private QuestionType questionType = QuestionType.SINGLE_CHOICE;

    /**
     * MBTI维度(E/I, S/N, T/F, J/P)
     */
    @Size(max = 20, message = "维度长度不能超过20个字符")
    @TableField("dimension")
    private String dimension;

    /**
     * 方向(1:正向, -1:反向)
     */
    @TableField("direction")
    private Integer direction = 1;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder = 0;

    /**
     * 是否必答
     */
    @TableField("is_required")
    private Boolean isRequired = true;

    /**
     * 状态
     */
    @TableField("status")
    private QuestionStatus status = QuestionStatus.ACTIVE;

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
     * 非数据库字段：关联的选项列表
     */
    @TableField(exist = false)
    private java.util.List<Option> options;

    /**
     * 非数据库字段：关联的测试对象
     */
    @TableField(exist = false)
    private Test test;

    /**
     * 题目类型枚举
     */
    public enum QuestionType {
        SINGLE_CHOICE,   // 单选题
        MULTIPLE_CHOICE, // 多选题
        TEXT,            // 文本题
        SCALE            // 量表题
    }

    /**
     * 题目状态枚举
     */
    public enum QuestionStatus {
        ACTIVE,   // 启用
        INACTIVE  // 禁用
    }
}