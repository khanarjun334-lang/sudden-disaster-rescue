package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.Team;
import com.niit.qgj.service.TeamService;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@Validated
@Tag(name = "团队管理", description = "团队的增删改查")
public class TeamController {
    private final TeamService service;
    public TeamController(TeamService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部团队")
    public Result<List<Team>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取团队")
    public Result<Team> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "团队不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建团队")
    public Result<Team> create(@RequestBody @Valid Team entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新团队")
    public Result<Team> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid Team entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "团队不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除团队")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "团队不存在");
    }
}