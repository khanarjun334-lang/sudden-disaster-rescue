package com.niit.qgj.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.qgj.dao.VolunteerApplicationDao;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.VolunteerApplication;
import com.niit.qgj.entity.enums.UserType;
import com.niit.qgj.entity.enums.VolunteerApplicationStatus;
import com.niit.qgj.service.VolunteerApplicationService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class VolunteerApplicationServiceImpl implements VolunteerApplicationService {

    @Resource
    private VolunteerApplicationDao dao;
    @Resource
    private UserDao userDao;
    private final ObjectMapper mapper = new ObjectMapper();

    

    @Override
    public Optional<VolunteerApplication> get(Long id) {
        return dao.findById(id);
    }

    @Override
    public Optional<VolunteerApplication> getLatestForUser(Long userId) {
        return dao.findLatestByUserId(userId);
    }

    @Override
    public VolunteerApplication create(Long userId, String remark, List<String> imageUrls) {
        Optional<User> ou = userDao.findById(userId);
        User u = ou.orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (u.getUserType() == UserType.志愿者 || u.getUserType() == UserType.队伍成员) {
            throw new IllegalStateException("当前角色无需申请");
        }
        Optional<VolunteerApplication> latest = dao.findLatestByUserId(userId);
        if (latest.isPresent()) {
            VolunteerApplicationStatus st = latest.get().getStatus();
            if (st == VolunteerApplicationStatus.待审核) {
                throw new IllegalStateException("已有待审核申请，勿重复提交");
            }
        }
        VolunteerApplication va = new VolunteerApplication();
        va.setApplicant(u);
        va.setStatus(VolunteerApplicationStatus.待审核);
        va.setRemark(remark);
        try {
            String json = mapper.writeValueAsString(imageUrls != null ? imageUrls : Collections.emptyList());
            va.setMediaUrls(json);
        } catch (Exception e) { va.setMediaUrls("[]"); }
        va.setCreatedAt(LocalDateTime.now());
        va.setUpdatedAt(LocalDateTime.now());
        dao.insert(va);
        return va;
    }

    @Override
    public Optional<VolunteerApplication> approve(Long id, Long reviewerUserId, String reviewerComment) {
        Optional<VolunteerApplication> ov = dao.findById(id);
        if (!ov.isPresent()) return Optional.empty();
        VolunteerApplication va = ov.get();
        va.setStatus(VolunteerApplicationStatus.已通过);
        va.setReviewerComment(reviewerComment);
        va.setReviewedAt(LocalDateTime.now());
        User reviewer = userDao.findById(reviewerUserId).orElse(null);
        if (reviewer != null) va.setReviewedBy(reviewer);
        va.setUpdatedAt(LocalDateTime.now());
        dao.update(va);
        // 升级用户角色为志愿者
        User applicant = userDao.findById(va.getApplicant().getId()).orElse(null);
        if (applicant != null) {
            applicant.setUserType(UserType.志愿者);
            userDao.update(applicant);
        }
        return Optional.of(va);
    }

    @Override
    public Optional<VolunteerApplication> reject(Long id, Long reviewerUserId, String reviewerComment) {
        Optional<VolunteerApplication> ov = dao.findById(id);
        if (!ov.isPresent()) return Optional.empty();
        VolunteerApplication va = ov.get();
        va.setStatus(VolunteerApplicationStatus.已拒绝);
        va.setReviewerComment(reviewerComment);
        va.setReviewedAt(LocalDateTime.now());
        User reviewer = userDao.findById(reviewerUserId).orElse(null);
        if (reviewer != null) va.setReviewedBy(reviewer);
        va.setUpdatedAt(LocalDateTime.now());
        dao.update(va);
        return Optional.of(va);
    }

    @Override
    public List<VolunteerApplication> list(String status, int page, int size) {
        int p = page <= 0 ? 1 : page;
        int s = size <= 0 ? 10 : size;
        int offset = (p - 1) * s;
        String filter = status;
        if (filter != null) {
            String e = filter.trim().toLowerCase();
            if (e.equals("pending")) filter = VolunteerApplicationStatus.待审核.name();
            else if (e.equals("approved")) filter = VolunteerApplicationStatus.已通过.name();
            else if (e.equals("rejected")) filter = VolunteerApplicationStatus.已拒绝.name();
        }
        return dao.findPage(filter, offset, s);
    }
}
