package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.service.DisasterEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@Validated
@Tag(name = "灾情详情", description = "灾情详情的增删改查")
public class DisasterEventController {
    private final DisasterEventService service;
    public DisasterEventController(DisasterEventService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部事件")
    public Result<List<DisasterEvent>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取事件")
    public Result<DisasterEvent> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "事件不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建事件")
    public Result<DisasterEvent> create(@RequestBody @Valid DisasterEvent entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新事件")
    public Result<DisasterEvent> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid DisasterEvent entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "事件不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除事件")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "事件不存在");
    }
}