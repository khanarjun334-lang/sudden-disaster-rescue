package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.enums.MessageStatus;
import com.niit.qgj.service.MessageRecordService;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.enums.UserType;
import com.niit.qgj.websocket.NotificationWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/message-records")
@Validated
@Tag(name = "消息记录", description = "消息发送记录的增删改查")
public class MessageRecordController {
    private final MessageRecordService service;
    private final NotificationWebSocketHandler wsHandler;
    private final ObjectMapper mapper;
    private final UserDao userDao;
    public MessageRecordController(MessageRecordService service, NotificationWebSocketHandler wsHandler, ObjectMapper mapper, UserDao userDao) { this.service = service; this.wsHandler = wsHandler; this.mapper = mapper; this.userDao = userDao; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部消息记录")
    public Result<List<MessageRecord>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取消息记录")
    public Result<MessageRecord> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "消息记录不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建消息记录")
    public Result<MessageRecord> create(@RequestBody @Valid MessageRecord entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新消息记录")
    public Result<MessageRecord> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid MessageRecord entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "消息记录不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除消息记录")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "消息记录不存在");
    }

    @PostMapping("/delivered/{id}")
    @SaCheckLogin
    @Operation(summary = "标记为已送达（已读）")
    public Result<Void> markDelivered(@PathVariable @NotNull @Positive Long id) {
        Long uid = StpUtil.getLoginIdAsLong();
        boolean admin = userDao.findById(uid).map(u -> u.getUserType() == UserType.管理员).orElse(false);
        Optional<MessageRecord> opt = service.get(id);
        if (!opt.isPresent()) { return Result.fail(404, "消息记录不存在"); }
        MessageRecord rec = opt.get();
        User ru = rec.getReceiverUser();
        if (!admin) {
            if (ru != null && ru.getId() != null && !ru.getId().equals(uid)) { return Result.fail(403, "无权限操作该通知"); }
        }
        boolean ok = service.markDelivered(id, uid, admin);
        if (!ok) { return Result.fail(409, "状态未更新"); }
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "notification_update");
            payload.put("id", id);
            payload.put("status", "已送达");
            payload.put("delivered_at", java.time.LocalDateTime.now().toString());
            Long pushUid = ru != null && ru.getId()!=null ? ru.getId() : uid;
            wsHandler.sendToUser(pushUid, mapper.writeValueAsString(payload));
        } catch (Exception ignored) {}
        return Result.ok();
    }

    @PostMapping("/soft-delete/{id}")
    @SaCheckLogin
    @Operation(summary = "软删除通知（前端隐藏）")
    public Result<Void> softDelete(@PathVariable @NotNull @Positive Long id) {
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<MessageRecord> opt = service.get(id);
        if (!opt.isPresent()) { return Result.fail(404, "消息记录不存在"); }
        MessageRecord rec = opt.get();
        User ru = rec.getReceiverUser();
        if (ru != null && ru.getId() != null && !ru.getId().equals(uid)) {
            return Result.fail(403, "无权限操作该通知");
        }
        rec.setIsDeleted(true);
        service.update(id, rec);
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "notification_update");
            payload.put("id", id);
            payload.put("is_deleted", true);
            wsHandler.sendToUser(uid, mapper.writeValueAsString(payload));
        } catch (Exception ignored) {}
        return Result.ok();
    }

    @PostMapping("/status/delivered/{id}")
    @SaCheckLogin
    @Operation(summary = "单条标记为已送达")
    public Result<Void> markDeliveredV2(@PathVariable @NotNull @Positive Long id) {
        return markDelivered(id);
    }

    @PostMapping("/status/mark-all-delivered")
    @SaCheckLogin
    @Operation(summary = "批量标记已送达")
    public Result<Map<String, Object>> markAllDelivered(@RequestBody(required = false) Map<String, Object> body) {
        Long operatorId = StpUtil.getLoginIdAsLong();
        boolean admin = userDao.findById(operatorId).map(u -> u.getUserType() == UserType.管理员).orElse(false);
        Long targetUserId = operatorId;
        if (admin && body != null) {
            Object v = body.get("userId");
            if (v != null) {
                try { targetUserId = Long.valueOf(String.valueOf(v)); } catch (Exception ignored) {}
            }
        }
        int affected = service.markAllDeliveredForUser(targetUserId, operatorId, admin);
        Map<String, Object> resp = new HashMap<>();
        resp.put("affected", affected);
        return Result.ok(resp);
    }
}