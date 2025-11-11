package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;
import com.niit.qgj.entity.enums.AssignmentStatus;
import com.niit.qgj.entity.enums.AssignmentType;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 任务指派实体，对应表 `task_assignment`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "task_assignment",
       indexes = {
           @Index(name = "idx_assignment_task", columnList = "task_id"),
           @Index(name = "idx_assignment_user", columnList = "assignee_user_id"),
           @Index(name = "idx_assignment_team", columnList = "assignee_team_id")
})
public class TaskAssignment {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 任务 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    @Comment("任务ID")
    private Task task;

    /** 指派类型：volunteer|team|user */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "assignee_type", length = 32, nullable = false)
    @Comment("指派类型：volunteer|team|user")
    private AssignmentType assigneeType;

    /** 指派用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_user_id")
    @Comment("指派用户ID（志愿者/用户）")
    private User assigneeUser;

    /** 指派队伍 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_team_id")
    @Comment("指派队伍ID（救援队）")
    private Team assigneeTeam;

    /** 角色提示 */
    @Size(max = 64)
    @Column(name = "role_hint", length = 64)
    @Comment("角色提示（如：疏散/医疗/消防）")
    private String roleHint;

    /** 状态：assigned|accepted|rejected|in_progress|completed|cancelled */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：assigned|accepted|rejected|in_progress|completed|cancelled")
    private AssignmentStatus status;

    /** 接受时间 */
    @Column(name = "accepted_at")
    @Comment("接受时间")
    private LocalDateTime acceptedAt;

    /** 开始时间 */
    @Column(name = "started_at")
    @Comment("开始时间")
    private LocalDateTime startedAt;

    /** 完成时间 */
    @Column(name = "finished_at")
    @Comment("完成时间")
    private LocalDateTime finishedAt;

    /** 创建时间 */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Comment("创建时间")
    private LocalDateTime createdAt;

    public void setId(Long id) { this.id = id; }
}