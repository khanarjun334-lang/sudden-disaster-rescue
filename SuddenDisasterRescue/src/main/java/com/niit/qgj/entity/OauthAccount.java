package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 第三方 OAuth 账户映射，对应表 `oauth_account`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "oauth_account",
       indexes = {
           @Index(name = "idx_oauth_provider_openid", columnList = "provider,open_id")
})
public class OauthAccount {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 关联用户 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Comment("关联用户ID")
    private User user;

    /** 登录提供方 */
    @NotBlank
    @Size(max = 32)
    @Column(name = "provider", length = 32, nullable = false)
    @Comment("登录提供方：WECHAT_MP等")
    private String provider;

    /** 第三方 OpenID */
    @NotBlank
    @Size(max = 64)
    @Column(name = "open_id", length = 64, nullable = false)
    @Comment("第三方OpenID（微信openid）")
    private String openId;

    /** 第三方 UnionID */
    @Size(max = 64)
    @Column(name = "union_id", length = 64)
    @Comment("第三方UnionID（微信unionid，可空）")
    private String unionId;

    /** 最近一次SessionKey */
    @Size(max = 128)
    @Column(name = "session_key", length = 128)
    @Comment("最近一次SessionKey（用于解密手机号等）")
    private String sessionKey;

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