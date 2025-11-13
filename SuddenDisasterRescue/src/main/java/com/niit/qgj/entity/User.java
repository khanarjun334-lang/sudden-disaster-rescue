package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import com.niit.qgj.entity.enums.UserStatus;
import com.niit.qgj.entity.enums.UserType;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 `user`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user",
       indexes = {
           @Index(name = "idx_user_status", columnList = "status"),
           @Index(name = "idx_user_type_status", columnList = "user_type,status")
})
public class User {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 用户名（唯一） */
    @NotBlank
    @Size(max = 64)
    @Column(name = "username", length = 64, nullable = false, unique = true)
    @Comment("用户名（唯一）")
    private String username;

    /** 昵称 */
    @Size(max = 64)
    @Column(name = "nickname", length = 64)
    @Comment("昵称")
    private String nickname;

    /** 手机号（唯一） */
    @Size(max = 20)
    @Pattern(regexp = "^[0-9+\\-]{5,20}$", message = "手机号格式不正确")
    @Column(name = "phone", length = 20, unique = true)
    @Comment("手机号（唯一）")
    private String phone;

    /** 邮箱（唯一） */
    @Email
    @Size(max = 128)
    @Column(name = "email", length = 128, unique = true)
    @Comment("邮箱（唯一）")
    private String email;

    /** 密码哈希 */
    @NotBlank
    @Size(max = 128)
    @Column(name = "password_hash", length = 128, nullable = false)
    @Comment("密码哈希")
    private String passwordHash;

    /** 用户类型：user|volunteer|team_member|admin */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", length = 32, nullable = false)
    @Comment("用户类型：user|volunteer|team_member|admin")
    private UserType userType;

    /** 状态：active|disabled|pending */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：active|disabled|pending")
    private UserStatus status;

    /** 头像地址 */
    @Size(max = 512)
    @Column(name = "avatar_url", length = 512)
    @Comment("头像地址")
    private String avatarUrl;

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