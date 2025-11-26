package com.niit.qgj.entity;

import lombok.Data;
import javax.persistence.*;
import com.niit.qgj.entity.enums.VolunteerApplicationStatus;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "volunteer_application")
public class VolunteerApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_user_id")
    private User applicant;

    @Column(name = "status", length = 16)
    @Enumerated(EnumType.STRING)
    private VolunteerApplicationStatus status;

    @Column(name = "remark", length = 512)
    private String remark;

    @Column(name = "media_urls")
    private String mediaUrls;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @Column(name = "reviewer_comment", length = 512)
    private String reviewerComment;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
