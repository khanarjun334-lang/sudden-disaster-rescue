package com.niit.qgj.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.niit.qgj.common.Result;
import com.niit.qgj.entity.VolunteerApplication;
import com.niit.qgj.service.VolunteerApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/volunteer-applications")
@Validated
@Tag(name = "志愿者申请", description = "普通用户申请成为志愿者与审核")
public class VolunteerApplicationController {
    private final VolunteerApplicationService service;
    public VolunteerApplicationController(VolunteerApplicationService service) { this.service = service; }

    @PostMapping("/create")
    @Operation(summary = "提交志愿者申请")
    public Result<VolunteerApplication> create(@RequestBody Map<String, Object> payload) {
        Long uid = null;
        try { uid = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        if (uid == null) return Result.fail(401, "未登录或登录已过期，请先登录");
        String remark = String.valueOf(payload.getOrDefault("remark", ""));
        Object imagesObj = payload.get("imageUrls");
        java.util.List<String> imageUrls = new java.util.ArrayList<>();
        if (imagesObj instanceof java.util.List) {
            for (Object o : ((java.util.List<?>) imagesObj)) { imageUrls.add(String.valueOf(o)); }
        }
        if (remark == null || remark.trim().isEmpty()) {
            return Result.fail(400, "申请说明不能为空");
        }
        try {
            VolunteerApplication va = service.create(uid, remark, imageUrls);
            return Result.ok(va);
        } catch (IllegalStateException e) {
            return Result.fail(409, e.getMessage());
        } catch (IllegalArgumentException e) {
            return Result.fail(404, e.getMessage());
        }
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的最新志愿者申请")
    public Result<VolunteerApplication> my() {
        Long uid = null;
        try { uid = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        if (uid == null) return Result.fail(401, "未登录或登录已过期，请先登录");
        return service.getLatestForUser(uid).map(Result::ok).orElse(Result.ok(null));
    }

    @GetMapping("/list")
    @Operation(summary = "管理员分页查看志愿者申请")
    public Result<List<VolunteerApplication>> list(@RequestParam(value = "status", required = false) String status,
                                                   @RequestParam(value = "page", required = false) Integer page,
                                                   @RequestParam(value = "size", required = false) Integer size) {
        try {
            cn.dev33.satoken.stp.StpUtil.checkRole("管理员");
        } catch (Exception e) {
            return Result.fail(403, "权限不足，仅管理员可查看");
        }
        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        return Result.ok(service.list(status, p, s));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "管理员审核通过")
    public Result<VolunteerApplication> approve(@PathVariable @NotNull @Positive Long id,
                                                @RequestBody(required = false) Map<String, Object> payload) {
        try { StpUtil.checkRole("管理员"); } catch (Exception e) { return Result.fail(403, "权限不足，仅管理员可操作"); }
        Long reviewerId = null;
        try { reviewerId = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        String comment = payload != null ? String.valueOf(payload.getOrDefault("comment", "")) : "";
        return service.approve(id, reviewerId, comment).map(Result::ok).orElse(Result.fail(404, "申请不存在"));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "管理员审核拒绝")
    public Result<VolunteerApplication> reject(@PathVariable @NotNull @Positive Long id,
                                               @RequestBody(required = false) Map<String, Object> payload) {
        try { StpUtil.checkRole("管理员"); } catch (Exception e) { return Result.fail(403, "权限不足，仅管理员可操作"); }
        Long reviewerId = null;
        try { reviewerId = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        String comment = payload != null ? String.valueOf(payload.getOrDefault("comment", "")) : "";
        return service.reject(id, reviewerId, comment).map(Result::ok).orElse(Result.fail(404, "申请不存在"));
    }
}
