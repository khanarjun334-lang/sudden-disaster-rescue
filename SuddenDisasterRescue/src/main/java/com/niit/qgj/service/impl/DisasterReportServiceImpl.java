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
        try {
            java.lang.reflect.Field roleField = inSite.getClass().getDeclaredField("role");
            roleField.setAccessible(true);
            roleField.set(inSite, "管理员");
        } catch (Exception ignored) {}
        notificationPublisher.publish(inSite);

        NotificationEvent sms = new NotificationEvent();
        sms.sceneCode = inSite.sceneCode;
        sms.channel = Channel.短信;
        sms.title = inSite.title;
        sms.content = inSite.content;
        sms.audienceType = inSite.audienceType;
        try {
            java.lang.reflect.Field roleField2 = sms.getClass().getDeclaredField("role");
            roleField2.setAccessible(true);
            roleField2.set(sms, "管理员");
        } catch (Exception ignored) {}
        notificationPublisher.publish(sms);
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
        if (r.getTemplateCode() != null && r.getTemplateCode().trim().isEmpty()) r.setTemplateCode(null);
        if (r.getAddress() != null && r.getAddress().trim().isEmpty()) r.setAddress(null);
        if (r.getMediaUrls() != null) {
            String m = r.getMediaUrls().trim();
            if (m.isEmpty()) r.setMediaUrls(null);
        }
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