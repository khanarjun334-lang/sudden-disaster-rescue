package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.entity.enums.MessageStatus;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 通知记录实体，对应表 `message_record`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "message_record",
       indexes = {
           @Index(name = "idx_record_scene_channel", columnList = "scene_code,channel"),
           @Index(name = "idx_record_status_sent", columnList = "status,sent_at"),
           @Index(name = "idx_record_receiver_user", columnList = "receiver_user_id")
})
public class MessageRecord {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 场景编码（触发来源） */
    @NotBlank
    @Size(max = 64)
    @Column(name = "scene_code", length = 64, nullable = false)
    @Comment("场景编码（触发来源）")
    private String sceneCode;

    /** 渠道：platform_notice|announcement|sms|email */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", length = 32, nullable = false)
    @Comment("渠道：platform_notice|announcement|sms|email")
    private Channel channel;

    /** 标题（平台/邮箱用） */
    @NotBlank
    @Size(max = 128)
    @Column(name = "title", length = 128, nullable = false)
    @Comment("标题（平台/邮箱用）")
    private String title;

    /** 实际发送内容（<=2048） */
    @NotBlank
    @Size(max = 2048)
    @Column(name = "content", length = 2048, nullable = false)
    @Comment("实际发送内容（<=2048）")
    private String content;

    /** 受众类型：USER|ROLE|ALL */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "audience_type", length = 32, nullable = false)
    @Comment("受众类型：USER|ROLE|ALL")
    private AudienceType audienceType;

    /** 接收用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_user_id")
    @Comment("接收用户ID（USER时使用）")
    private User receiverUser;

    /** 状态：pending|sent|delivered|failed */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：pending|sent|delivered|failed")
    private MessageStatus status;

    /** 调用链追踪ID */
    @Size(max = 64)
    @Column(name = "trace_id", length = 64)
    @Comment("调用链追踪ID（用于排障）")
    private String traceId;

    /** 发送时间 */
    @Column(name = "sent_at")
    @Comment("发送时间")
    private LocalDateTime sentAt;

    /** 送达时间 */
    @Column(name = "delivered_at")
    @Comment("送达时间")
    private LocalDateTime deliveredAt;

    @Column(name = "is_deleted", nullable = false)
    @Comment("是否已软删除")
    private Boolean isDeleted = false;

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