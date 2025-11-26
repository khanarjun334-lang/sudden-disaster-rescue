package com.niit.qgj.service;

import com.niit.qgj.entity.VolunteerApplication;

import java.util.List;
import java.util.Optional;

public interface VolunteerApplicationService {
    Optional<VolunteerApplication> get(Long id);
    Optional<VolunteerApplication> getLatestForUser(Long userId);
    VolunteerApplication create(Long userId, String remark, java.util.List<String> imageUrls);
    Optional<VolunteerApplication> approve(Long id, Long reviewerUserId, String reviewerComment);
    Optional<VolunteerApplication> reject(Long id, Long reviewerUserId, String reviewerComment);
    List<VolunteerApplication> list(String status, int page, int size);
}
