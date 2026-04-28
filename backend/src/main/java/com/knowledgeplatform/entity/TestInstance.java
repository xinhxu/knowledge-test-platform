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
 * 测试实例表实体类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("test_instances")
public class TestInstance implements Serializable {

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
     * 发布链接ID
     */
    @TableField("publish_link_id")
    private Long publishLinkId;

    /**
     * 实例代码（用于生成一次性链接）
     */
    @Size(max = 32, message = "实例代码长度不能超过32个字符")
    @TableField("instance_code")
    private String instanceCode;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Size(max = 100, message = "用户ID长度不能超过100个字符")
    @TableField("user_id")
    private String userId;

    /**
     * 用户姓名
     */
    @Size(max = 100, message = "用户姓名长度不能超过100个字符")
    @TableField("user_name")
    private String userName;

    /**
     * 用户邮箱
     */
    @Size(max = 100, message = "用户邮箱长度不能超过100个字符")
    @TableField("user_email")
    private String userEmail;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 状态
     */
    @TableField("status")
    private InstanceStatus status = InstanceStatus.IN_PROGRESS;

    /**
     * 当前题目序号
     */
    @TableField("current_question")
    private Integer currentQuestion = 1;

    /**
     * 总题目数
     */
    @TableField("total_questions")
    private Integer totalQuestions = 0;

    /**
     * 已用时间(秒)
     */
    @TableField("time_spent")
    private Integer timeSpent = 0;

    /**
     * IP地址
     */
    @Size(max = 45, message = "IP地址长度不能超过45个字符")
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;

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
     * 使用时间（当实例被使用时记录）
     */
    @TableField("used_at")
    private LocalDateTime usedAt;

    /**
     * 非数据库字段：关联的测试对象
     */
    @TableField(exist = false)
    private Test test;

    /**
     * 非数据库字段：关联的答题记录列表
     */
    @TableField(exist = false)
    private java.util.List<Answer> answers;

    /**
     * 非数据库字段：关联的测试结果
     */
    @TableField(exist = false)
    private Result result;

    /**
     * 实例状态枚举
     */
    public enum InstanceStatus {
        ACTIVE,      // 活跃（可使用的链接）
        USED,        // 已使用（链接已被访问）
        IN_PROGRESS, // 进行中
        COMPLETED,   // 已完成
        EXPIRED      // 已过期
    }
}