package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.DisasterEventReport;
import com.niit.qgj.service.DisasterEventReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/event-reports")
@Validated
@Tag(name = "事件-上报映射", description = "事件与上报的关联关系管理")
public class DisasterEventReportController {
    private final DisasterEventReportService service;
    public DisasterEventReportController(DisasterEventReportService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部映射")
    public Result<List<DisasterEventReport>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取映射")
    public Result<DisasterEventReport> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "事件报告不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建映射")
    public Result<DisasterEventReport> create(@RequestBody @Valid DisasterEventReport entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新映射")
    public Result<DisasterEventReport> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid DisasterEventReport entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "事件报告不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除映射")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "事件报告不存在");
    }
}