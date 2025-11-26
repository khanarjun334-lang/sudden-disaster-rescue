package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.Task;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import cn.dev33.satoken.stp.StpUtil;

@RestController
@RequestMapping("/api/tasks")
@Validated
@Tag(name = "任务管理", description = "任务的增删改查")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部任务")
    public Result<List<Task>> list() { return Result.ok(service.list()); }
    @GetMapping("/my")
    @Operation(summary = "获取与我相关的任务")
    public Result<List<Task>> my(@RequestParam(value = "userId", required = false) Long userId) {
        Long uid = userId;
        try { if (uid == null) uid = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        if (uid == null) return Result.ok(java.util.Collections.emptyList());
        return Result.ok(service.listByUser(uid));
    }
    @GetMapping("/my-items")
    @Operation(summary = "获取与我相关的任务指派聚合（含事件详情）")
    public Result<java.util.List<com.niit.qgj.dto.MyTaskItemDTO>> myItems(@RequestParam(value = "userId", required = false) Long userId,
                                                                          @RequestParam(value = "status", required = false) String status,
                                                                          @RequestParam(value = "eventId", required = false) Long eventId,
                                                                          @RequestParam(value = "includeCancelled", required = false) Boolean includeCancelled) {
        Long uid = userId;
        try { if (uid == null) uid = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
        if (uid == null) return Result.ok(java.util.Collections.emptyList());
        Boolean inc = includeCancelled != null ? includeCancelled : Boolean.FALSE;
        return Result.ok(service.listMyItems(uid, status, eventId, inc));
    }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取任务")
    public Result<Task> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "任务不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建任务")
    public Result<Task> create(@RequestBody @Valid Task entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        try {
            if (entity.getCreatedByUser() == null || entity.getCreatedByUser().getId() == null) {
                Long uid = null;
                try { uid = StpUtil.getLoginIdAsLong(); } catch (Exception ignored) {}
                if (uid == null) uid = 1L;
                User u = new User();
                u.setId(uid);
                entity.setCreatedByUser(u);
            }
        } catch (Exception ignored) {}
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新任务")
    public Result<Task> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid Task entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "任务不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除任务")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "任务不存在");
    }
}
