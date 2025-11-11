package com.niit.qgj.entity;

import javax.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 灾情详情-上报记录映射实体，对应表 `disaster_event_report`
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "disaster_event_report",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_event_report", columnNames = {"event_id", "report_id"})
       },
       indexes = {
           @Index(name = "idx_event_id", columnList = "event_id"),
           @Index(name = "idx_report_id", columnList = "report_id")
})
public class DisasterEventReport {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Comment("主键ID")
    private Long id;

    /** 灾情详情 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    @Comment("灾情详情ID")
    private DisasterEvent event;

    /** 上报记录 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    @Comment("上报记录ID")
    private DisasterReport report;

    /** 创建时间 */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Comment("创建时间")
    private LocalDateTime createdAt;

    public void setId(Long id) { this.id = id; }
}