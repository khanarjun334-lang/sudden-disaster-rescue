package com.niit.qgj.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.qgj.dao.DisasterReportDao;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.entity.DisasterEventReport;
import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.entity.enums.EventStatus;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.notify.NotificationEvent;
import com.niit.qgj.notify.NotificationPublisher;
import com.niit.qgj.service.DisasterEventReportService;
import com.niit.qgj.service.DisasterEventService;
import com.niit.qgj.service.DisasterReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

@Service
public class DisasterReportServiceImpl implements DisasterReportService {
    private final DisasterReportDao dao;
    private final DisasterEventService disasterEventService;
    private final DisasterEventReportService disasterEventReportService;
    private final NotificationPublisher notificationPublisher;
    private final com.niit.qgj.dao.DisasterEventDao disasterEventDao;
    private final ObjectMapper objectMapper;

    public DisasterReportServiceImpl(DisasterReportDao dao,
                                     DisasterEventService disasterEventService,
                                     DisasterEventReportService disasterEventReportService,
                                     NotificationPublisher notificationPublisher,
                                     com.niit.qgj.dao.DisasterEventDao disasterEventDao,
                                     ObjectMapper objectMapper) {
        this.dao = dao;
        this.disasterEventService = disasterEventService;
        this.disasterEventReportService = disasterEventReportService;
        this.notificationPublisher = notificationPublisher;
        this.disasterEventDao = disasterEventDao;
        this.objectMapper = objectMapper;
    }

    public List<DisasterReport> list() { return dao.findAll(); }
    public Optional<DisasterReport> get(Long id) { return dao.findById(id); }

    @Transactional(rollbackFor = Exception.class)
    public DisasterReport create(DisasterReport entity) {
        normalizeReport(entity);
        dao.insert(entity);
        DisasterEvent existing = findExistingEventForReport(entity);
        boolean isNew = false;
        DisasterEvent event;
        if (existing != null) {
            event = existing;
        } else {
            event = generateDisasterEvent(entity);
            event.setMediaMergedUrls(initMediaFromReport(entity));
            disasterEventService.create(event);
            isNew = true;
        }
        DisasterEventReport mapping = DisasterEventReport.builder().event(event).report(entity).build();
        disasterEventReportService.create(mapping);
        if (!isNew) {
            mergeMediaToEvent(event, entity);
        }
        if (isNew) {
            publishAdminNotification(entity, event);
        }
        return entity;
    }

    public Optional<DisasterReport> update(Long id, DisasterReport entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }

    private DisasterEvent generateDisasterEvent(DisasterReport report) {
        Integer lvl = safeLevel(report.getLevel());
        BigDecimal lat = report.getLatitude();
        BigDecimal lng = report.getLongitude();
        return DisasterEvent.builder()
                .title(report.getTitle())
                .aiLevel(lvl)
                .centerLatitude(lat)
                .centerLongitude(lng)
                .alertRadiusM(1000)
                .intensity(lvl)
                .status(EventStatus.已创建待处置)
                .build();
    }

    private DisasterEvent findExistingEventForReport(DisasterReport report) {
        if (report == null || report.getTitle() == null || report.getLatitude() == null || report.getLongitude() == null) return null;
        java.math.BigDecimal delta = new java.math.BigDecimal("0.01");
        java.math.BigDecimal latMin = report.getLatitude().subtract(delta);
        java.math.BigDecimal latMax = report.getLatitude().add(delta);
        java.math.BigDecimal lngMin = report.getLongitude().subtract(delta);
        java.math.BigDecimal lngMax = report.getLongitude().add(delta);
        return disasterEventDao.findNearbyByTitleRecent(report.getTitle(), latMin, latMax, lngMin, lngMax).orElse(null);
    }

    private void publishAdminNotification(DisasterReport report, DisasterEvent event) {
        String content = buildNotificationContent(report, event);
        NotificationEvent inSite = new NotificationEvent();
        inSite.sceneCode = "DISASTER_REPORT";
        inSite.channel = Channel.站内通知;
        inSite.title = "新灾情上报通知";
        inSite.content = content;
        inSite.audienceType = AudienceType.角色群体;
        inSite.role = "管理员";
        notificationPublisher.publish(inSite);

        // 改为邮箱通知
        NotificationEvent email = new NotificationEvent();
        email.sceneCode = inSite.sceneCode;
        email.channel = Channel.电子邮件;
        email.title = inSite.title;
        email.content = inSite.content;
        email.audienceType = inSite.audienceType;
        email.role = "管理员";
        notificationPublisher.publish(email);
    }

    private String buildNotificationContent(DisasterReport report, DisasterEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append(report.getTitle() == null ? "" : report.getTitle().trim());
        String addr = report.getAddress();
        if (addr != null && !addr.trim().isEmpty()) {
            sb.append(" | 地点:").append(addr.trim());
        } else {
            sb.append(" | 坐标:").append(report.getLatitude()).append(",").append(report.getLongitude());
        }
        Integer lvl = safeLevel(report.getLevel());
        sb.append(" | 等级:").append(lvl);
        String desc = report.getDescription();
        if (desc != null && !desc.trim().isEmpty()) {
            String d = desc.trim();
            if (d.length() > 80) d = d.substring(0, 80);
            sb.append(" | 描述:").append(d);
        }
        return sb.toString();
    }

    private Integer safeLevel(Integer lvl) {
        if (lvl == null) return 1;
        if (lvl < 1) return 1;
        if (lvl > 5) return 5;
        return lvl;
    }

    private void normalizeReport(DisasterReport r) {
        if (r == null) return;
        
        // 智能优化标题
        if (r.getTitle() != null) {
            String title = r.getTitle().trim();
            // 如果标题是默认的"现场险情"或太短，尝试从描述生成更好的标题
            if (title.equals("现场险情") || title.equals("现场险情上报") || title.length() < 3) {
                String betterTitle = generateSmartTitle(r);
                if (betterTitle != null && !betterTitle.isEmpty()) {
                    r.setTitle(betterTitle);
                }
            }
        }
        
        if (r.getTemplateCode() != null && r.getTemplateCode().trim().isEmpty()) r.setTemplateCode(null);
        if (r.getAddress() != null && r.getAddress().trim().isEmpty()) r.setAddress(null);
        if (r.getMediaUrls() != null) {
            String m = r.getMediaUrls().trim();
            if (m.isEmpty()) r.setMediaUrls(null);
        }
    }
    
    private String generateSmartTitle(DisasterReport report) {
        if (report == null) return null;
        
        String desc = report.getDescription();
        if (desc == null || desc.trim().isEmpty()) {
            return "现场险情上报";
        }
        
        desc = desc.trim();
        
        // 关键词检测
        if (desc.contains("火") || desc.contains("烧") || desc.contains("着火") || desc.contains("燃")) {
            return "火灾险情";
        }
        if (desc.contains("水") || desc.contains("淹") || desc.contains("涝") || desc.contains("洪")) {
            return "洪水险情";
        }
        if (desc.contains("震") || desc.contains("地震")) {
            return "地震险情";
        }
        if (desc.contains("塌") || desc.contains("倒塌")) {
            return "建筑倒塌险情";
        }
        if (desc.contains("车祸") || desc.contains("撞车") || desc.contains("交通事故")) {
            return "交通事故";
        }
        if (desc.contains("伤") || desc.contains("受伤")) {
            return "人员受伤";
        }
        if (desc.contains("困") || desc.contains("被困") || desc.contains("求救")) {
            return "人员被困";
        }
        if (desc.contains("滑坡") || desc.contains("泥石流")) {
            return "地质灾害";
        }
        if (desc.contains("爆炸")) {
            return "爆炸事故";
        }
        if (desc.contains("毒") || desc.contains("泄漏") || desc.contains("化学品")) {
            return "危化品泄漏";
        }
        if (desc.contains("停电") || desc.contains("断电")) {
            return "电力故障";
        }
        if (desc.contains("漏水") || desc.contains("管道")) {
            return "管道破裂";
        }
        
        // 如果没有匹配关键词，使用描述前15个字
        if (desc.length() > 15) {
            return desc.substring(0, 15) + "...";
        }
        
        return desc;
    }

    private String initMediaFromReport(DisasterReport report) {
        if (report == null) return null;
        String m = report.getMediaUrls();
        if (m == null || m.trim().isEmpty()) return null;
        try {
            List<String> arr = parseUrlArray(m);
            if (arr.isEmpty()) return null;
            return objectMapper.writeValueAsString(arr);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void mergeMediaToEvent(DisasterEvent event, DisasterReport report) {
        if (event == null || report == null) return;
        try {
            List<String> current = parseUrlArray(event.getMediaMergedUrls());
            List<String> added = parseUrlArray(report.getMediaUrls());
            if (added.isEmpty()) return;
            java.util.Set<String> set = new LinkedHashSet<>(current);
            set.addAll(added);
            List<String> merged = new ArrayList<>(set);
            if (merged.isEmpty()) return;
            event.setMediaMergedUrls(objectMapper.writeValueAsString(merged));
            disasterEventService.update(event.getId(), event);
        } catch (Exception ignored) {}
    }

    private List<String> parseUrlArray(String json) {
        List<String> out = new ArrayList<>();
        if (json == null) return out;
        String s = json.trim();
        if (s.isEmpty()) return out;
        try {
            List<String> arr = objectMapper.readValue(s, new TypeReference<List<String>>(){});
            if (arr != null) {
                for (String u : arr) if (u != null && !u.trim().isEmpty()) out.add(u.trim());
            }
        } catch (Exception ignored) {
            String[] parts = s.split("[\\s,\n]+");
            for (String p : parts) if (p != null && !p.trim().isEmpty()) out.add(p.trim());
        }
        return out;
    }
}
