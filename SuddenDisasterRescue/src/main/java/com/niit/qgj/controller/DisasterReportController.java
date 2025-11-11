package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.service.DisasterReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Validated
@Tag(name = "灾情上报", description = "上报信息的增删改查")
public class DisasterReportController {
    private final DisasterReportService service;
    public DisasterReportController(DisasterReportService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部上报")
    public Result<List<DisasterReport>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取上报")
    public Result<DisasterReport> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "报告不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建上报")
    public Result<DisasterReport> create(@RequestBody @Valid DisasterReport entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新上报")
    public Result<DisasterReport> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid DisasterReport entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "报告不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除上报")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "报告不存在");
    }
}