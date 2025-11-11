package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import com.niit.qgj.entity.enums.EventStatus;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
/* Hibernate 5 不支持 JdbcTypeCode，降级移除 */

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 灾情详情（聚合）实体，对应表 `disaster_event`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "disaster_event",
       indexes = {
           @Index(name = "idx_event_status_created", columnList = "status,created_at"),
           @Index(name = "idx_event_center_lat_lng", columnList = "center_latitude,center_longitude")
})
public class DisasterEvent {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 灾情标题（聚合生成） */
    @NotBlank
    @Size(max = 128)
    @Column(name = "title", length = 128, nullable = false)
    @Comment("灾情标题（聚合生成）")
    private String title;

    /** AI综合等级（1-5） */
    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "ai_level", nullable = false)
    @Comment("AI综合等级（1-5）")
    private Integer aiLevel;

    /** 中心纬度 */
    @NotNull
    @Digits(integer = 10, fraction = 6)
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    @Column(name = "center_latitude", precision = 10, scale = 6, nullable = false)
    @Comment("中心纬度（聚合结果）")
    private BigDecimal centerLatitude;

    /** 中心经度 */
    @NotNull
    @Digits(integer = 10, fraction = 6)
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    @Column(name = "center_longitude", precision = 10, scale = 6, nullable = false)
    @Comment("中心经度（聚合结果）")
    private BigDecimal centerLongitude;

    /** 警戒圈半径（米） */
    @NotNull
    @Positive
    @Column(name = "alert_radius_m", nullable = false)
    @Comment("警戒圈半径（米）")
    private Integer alertRadiusM;

    /** 强度（1-5） */
    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "intensity", nullable = false)
    @Comment("强度（1-5）")
    private Integer intensity;

    /** 合成媒体链接（如360°漫游） */
    @Column(name = "media_merged_urls", columnDefinition = "JSON")
    @Comment("合成媒体链接（如360°漫游）")
    private String mediaMergedUrls;

    /** 验证人用户 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id")
    @Comment("验证人用户ID（管理员）")
    private User verifiedByUser;

    /** 验证时间 */
    @Column(name = "verified_at")
    @Comment("验证时间")
    private LocalDateTime verifiedAt;

    /** 验证来源 */
    @Size(max = 128)
    @Column(name = "verify_source", length = 128)
    @Comment("验证来源（如新闻API）")
    private String verifySource;

    /** 状态：open|in_progress|resolved|closed */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：open|in_progress|resolved|closed")
    private EventStatus status;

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