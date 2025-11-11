package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.PushStrategy;
import com.niit.qgj.service.PushStrategyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/push-strategies")
@Validated
@Tag(name = "推送策略", description = "消息推送策略的增删改查")
public class PushStrategyController {
    private final PushStrategyService service;
    public PushStrategyController(PushStrategyService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部推送策略")
    public Result<List<PushStrategy>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取推送策略")
    public Result<PushStrategy> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "推送策略不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建推送策略")
    public Result<PushStrategy> create(@RequestBody @Valid PushStrategy entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新推送策略")
    public Result<PushStrategy> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid PushStrategy entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "推送策略不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除推送策略")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "推送策略不存在");
    }
}