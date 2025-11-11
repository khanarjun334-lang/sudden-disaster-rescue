package com.niit.qgj.entity;

import javax.persistence.*;
import javax.validation.constraints.*;
import com.niit.qgj.entity.enums.ReportStatus;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
/* Hibernate 5 不支持 JdbcTypeCode，降级移除 */

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 灾情上报实体，对应表 `disaster_report`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "disaster_report",
       indexes = {
           @Index(name = "idx_report_status_created", columnList = "status,created_at"),
           @Index(name = "idx_report_level", columnList = "level"),
           @Index(name = "idx_report_lat_lng", columnList = "latitude,longitude")
})
public class DisasterReport {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 上报人用户 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_user_id", nullable = false)
    @Comment("上报人用户ID")
    private User reporter;

    /** 上报模板编码 */
    @Size(max = 32)
    @Column(name = "template_code", length = 32)
    @Comment("上报模板编码（如：火灾模板）")
    private String templateCode;

    /** 上报标题 */
    @NotBlank
    @Size(max = 128)
    @Column(name = "title", length = 128, nullable = false)
    @Comment("上报标题")
    private String title;

    /** 详细描述 */
    @Column(name = "description", columnDefinition = "TEXT")
    @Comment("详细描述")
    private String description;

    /** 灾害等级（1-5） */
    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "level", nullable = false)
    @Comment("灾害等级（1-5，用户选择或系统推断）")
    private Integer level;

    /** 纬度（GCJ-02） */
    @NotNull
    @Digits(integer = 10, fraction = 6)
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    @Column(name = "latitude", precision = 10, scale = 6, nullable = false)
    @Comment("纬度（GCJ-02）")
    private BigDecimal latitude;

    /** 经度（GCJ-02） */
    @NotNull
    @Digits(integer = 10, fraction = 6)
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    @Column(name = "longitude", precision = 10, scale = 6, nullable = false)
    @Comment("经度（GCJ-02）")
    private BigDecimal longitude;

    /** 地址（逆地理编码） */
    @Size(max = 256)
    @Column(name = "address", length = 256)
    @Comment("地址（逆地理编码）")
    private String address;

    /** 媒体链接（图片/视频） */
    @Column(name = "media_urls", columnDefinition = "JSON")
    @Comment("媒体链接（图片/视频）")
    private String mediaUrls;

    /** 状态：pending|verified|assigned|resolved|rejected */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    @Comment("状态：pending|verified|assigned|resolved|rejected")
    private ReportStatus status;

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