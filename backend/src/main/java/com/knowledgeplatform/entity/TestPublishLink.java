package com.knowledgeplatform.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("test_publish_links")
public class TestPublishLink implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("test_id")
    private Long testId;

    @TableField("link_code")
    private String linkCode;

    @TableField("status")
    private PublishLinkStatus status = PublishLinkStatus.ACTIVE;

    @TableField("allow_retest")
    private Boolean allowRetest = true;

    @TableField("open_count")
    private Integer openCount = 0;

    @TableField("completed_count")
    private Integer completedCount = 0;

    @TableField("opened_at")
    private LocalDateTime openedAt;

    @TableField("last_opened_at")
    private LocalDateTime lastOpenedAt;

    @TableField("last_completed_at")
    private LocalDateTime lastCompletedAt;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum PublishLinkStatus {
        ACTIVE,
        OPENED,
        CLOSED
    }
}
