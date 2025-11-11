package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import com.niit.qgj.entity.enums.TaskStatus;
import com.niit.qgj.entity.enums.TaskType;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 救援任务实体，对应表 `task`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "task",
       indexes = {
           @Index(name = "idx_task_event", columnList = "event_id"),
           @Index(name = "idx_task_status_priority", columnList = "status,priority")
})
public class Task {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 关联灾情详情 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    @Comment("关联灾情详情ID")
    private DisasterEvent event;

    /** 任务标题 */
    @NotBlank
    @Size(max = 128)
    @Column(name = "title", length = 128, nullable = false)
    @Comment("任务标题")
    private String title;

    /** 任务类型：evacuation|firefight|medical|traffic|command */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 64, nullable = false)
    @Comment("任务类型：evacuation|firefight|medical|traffic|command")
    private TaskType type;

    /** 优先级（1-5） */
    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "priority", nullable = false)
    @Comment("优先级（1-5）")
    private Integer priority;

    /** 任务描述 */
    @Column(name = "description", columnDefinition = "TEXT")
    @Comment("任务描述")
    private String description;

    /** 状态：created|assigned|in_progress|completed|cancelled */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：created|assigned|in_progress|completed|cancelled")
    private TaskStatus status;

    /** 创建人用户 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    @Comment("创建人用户ID（管理员）")
    private User createdByUser;

    /** 创建时间 */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Comment("创建时间")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Comment("更新时间")
    private LocalDateTime updatedAt;

    public void setId(Long id) { this.id = id; }
}