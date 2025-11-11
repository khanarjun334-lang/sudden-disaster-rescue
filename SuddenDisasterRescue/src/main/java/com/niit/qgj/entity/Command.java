package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import com.niit.qgj.entity.enums.CommandStatus;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 指令实体，对应表 `command`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "command",
       indexes = {
           @Index(name = "idx_command_task", columnList = "task_id"),
           @Index(name = "idx_command_target_user", columnList = "target_user_id"),
           @Index(name = "idx_command_target_team", columnList = "target_team_id")
})
public class Command {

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

    /** 目标用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_user_id")
    @Comment("目标用户ID（可空）")
    private User targetUser;

    /** 目标队伍 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_team_id")
    @Comment("目标队伍ID（可空）")
    private Team targetTeam;

    /** 指令内容（语音转文字） */
    @NotBlank
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    @Comment("指令内容（语音转文字）")
    private String content;

    /** 状态：issued|acknowledged|completed|cancelled */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：issued|acknowledged|completed|cancelled")
    private CommandStatus status;

    /** 发布人用户 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issued_by_user_id", nullable = false)
    @Comment("发布人用户ID（管理员）")
    private User issuedByUser;

    /** 发布时刻 */
    @CreationTimestamp
    @Column(name = "issued_at", nullable = false)
    @Comment("发布时刻")
    private LocalDateTime issuedAt;

    /** 确认时刻 */
    @Column(name = "acknowledged_at")
    @Comment("确认时刻")
    private LocalDateTime acknowledgedAt;

    /** 完成时刻 */
    @Column(name = "completed_at")
    @Comment("完成时刻")
    private LocalDateTime completedAt;

    public void setId(Long id) { this.id = id; }
}