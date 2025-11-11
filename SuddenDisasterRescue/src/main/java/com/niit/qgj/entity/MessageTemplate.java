package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;
import com.niit.qgj.entity.enums.Channel;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 通知模板实体，对应表 `message_template`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "message_template",
       indexes = {
           @Index(name = "idx_template_channel_enabled", columnList = "channel,enabled")
})
public class MessageTemplate {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 模板编码（唯一） */
    @NotBlank
    @Size(max = 64)
    @Column(name = "code", length = 64, nullable = false, unique = true)
    @Comment("模板编码（唯一）")
    private String code;

    /** 渠道：platform_notice|announcement|sms|email */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", length = 32, nullable = false)
    @Comment("渠道：platform_notice|announcement|sms|email")
    private Channel channel;

    /** 标题（用于平台/邮箱） */
    @NotBlank
    @Size(max = 128)
    @Column(name = "title", length = 128, nullable = false)
    @Comment("标题（用于平台/邮箱）")
    private String title;

    /** 内容模板（可含占位符，<=2048） */
    @NotBlank
    @Size(max = 2048)
    @Column(name = "content_template", length = 2048, nullable = false)
    @Comment("内容模板（可含占位符，<=2048）")
    private String contentTemplate;

    /** 是否启用 */
    @Column(name = "enabled", nullable = false)
    @Comment("是否启用")
    private Boolean enabled = true;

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