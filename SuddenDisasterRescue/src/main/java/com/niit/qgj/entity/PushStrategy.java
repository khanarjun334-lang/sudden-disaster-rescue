package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import com.niit.qgj.entity.enums.Channel;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 推送策略实体，对应表 `push_strategy`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "push_strategy",
       indexes = {
           @Index(name = "idx_strategy_user", columnList = "user_id"),
           @Index(name = "idx_strategy_template", columnList = "template_id")
})
public class PushStrategy {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 角色 */
    @Size(max = 255)
    @Column(name = "role", length = 255)
    @Comment("角色")
    private String role;

    /** 用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @Comment("用户ID")
    private User user;

    /** 模板 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    @Comment("模板ID")
    private MessageTemplate template;

    /** 渠道：platform_notice|announcement|sms|email */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", length = 32, nullable = false)
    @Comment("渠道：platform_notice|announcement|sms|email")
    private Channel channel;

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