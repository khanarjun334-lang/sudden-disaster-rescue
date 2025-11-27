package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.service.TaskAssignmentService;
import com.niit.qgj.entity.enums.AssignmentStatus;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task-assignments")
@Validated
@Tag(name = "任务指派", description = "任务分配的增删改查")
public class TaskAssignmentController {
    private final TaskAssignmentService service;
    public TaskAssignmentController(TaskAssignmentService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部任务分配")
    public Result<List<TaskAssignment>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取任务分配")
    public Result<TaskAssignment> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "任务分配不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建任务分配")
    public Result<TaskAssignment> create(@RequestBody @Valid TaskAssignment entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新任务分配")
    public Result<TaskAssignment> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid TaskAssignment entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "任务分配不存在"));
    }

    @PostMapping("/complete/{id}")
    @Operation(summary = "标记任务分配为已完成（志愿者使用）")
    public Result<TaskAssignment> complete(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(ex -> {
            ex.setStatus(AssignmentStatus.已完成);
            ex.setFinishedAt(LocalDateTime.now());
            return service.update(id, ex).map(Result::ok).orElse(Result.fail(500, "更新失败"));
        }).orElse(Result.fail(404, "任务分配不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除任务分配")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "任务分配不存在");
    }
}
