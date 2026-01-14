package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.Command;
import com.niit.qgj.service.CommandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @deprecated 指令管理模块已废弃，不再使用
 */
@Deprecated
@RestController
@RequestMapping("/api/commands")
@Validated
@Tag(name = "指令管理", description = "指令的增删改查（已废弃）")
public class CommandController {
    private final CommandService service;
    public CommandController(CommandService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部指令")
    public Result<List<Command>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取指令")
    public Result<Command> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "指令不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建指令")
    public Result<Command> create(@RequestBody @Valid Command entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新指令")
    public Result<Command> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid Command entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "指令不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除指令")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "指令不存在");
    }
}