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
 * 选项表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("options")
public class Option implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 题目ID
     */
    @NotNull(message = "题目ID不能为空")
    @TableField("question_id")
    private Long questionId;

    /**
     * 选项内容
     */
    @NotBlank(message = "选项内容不能为空")
    @Size(max = 500, message = "选项内容长度不能超过500个字符")
    @TableField("option_text")
    private String optionText;

    /**
     * 选项值
     */
    @NotBlank(message = "选项值不能为空")
    @Size(max = 50, message = "选项值长度不能超过50个字符")
    @TableField("option_value")
    private String optionValue;

    /**
     * 得分
     */
    @TableField("score")
    private Integer score = 0;

    /**
     * MBTI维度
     */
    @Size(max = 20, message = "MBTI维度长度不能超过20个字符")
    @TableField("dimension")
    private String dimension;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder = 0;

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
     * 非数据库字段：关联的题目对象
     */
    @TableField(exist = false)
    private Question question;

}