package com.knowledgeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 答题记录表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("answers")
public class Answer implements Serializable {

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
     * 题目ID
     */
    @NotNull(message = "题目ID不能为空")
    @TableField("question_id")
    private Long questionId;

    /**
     * 选项ID
     */
    @TableField("option_id")
    private Long optionId;

    /**
     * 答案内容
     */
    @TableField("answer_text")
    private String answerText;

    /**
     * 得分
     */
    @TableField("score")
    private Integer score = 0;

    /**
     * 答题用时(秒)
     */
    @TableField("time_spent")
    private Integer timeSpent = 0;

    /**
     * 是否正确
     */
    @TableField("is_correct")
    private Boolean isCorrect;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 非数据库字段：关联的测试实例对象
     */
    @TableField(exist = false)
    private TestInstance testInstance;

    /**
     * 非数据库字段：关联的题目对象
     */
    @TableField(exist = false)
    private Question question;

    /**
     * 非数据库字段：关联的选项对象
     */
    @TableField(exist = false)
    private Option option;

}