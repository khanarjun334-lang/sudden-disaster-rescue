package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 救援队伍实体，对应表 `team`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "team",
       indexes = {
           @Index(name = "idx_team_leader", columnList = "leader_user_id")
})
public class Team {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 队伍编码（唯一） */
    @NotBlank
    @Size(max = 64)
    @Column(name = "code", length = 64, nullable = false, unique = true)
    @Comment("队伍编码（唯一）")
    private String code;

    /** 队伍名称（中文） */
    @NotBlank
    @Size(max = 128)
    @Column(name = "name", length = 128, nullable = false)
    @Comment("队伍名称（中文）")
    private String name;

    /** 队长用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_user_id")
    @Comment("队长用户ID")
    private User leaderUser;

    /** 状态：active|disabled */
    @NotBlank
    @Size(max = 32)
    @Pattern(regexp = "^(active|disabled)$", message = "队伍状态非法")
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：active|disabled")
    private String status;

    /** 创建时间 */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Comment("创建时间")
    private LocalDateTime createdAt;

    public void setId(Long id) { this.id = id; }
}