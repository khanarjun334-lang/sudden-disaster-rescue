package com.niit.qgj.controller;

import com.niit.qgj.common.PageRequest;
import com.niit.qgj.common.PageResponse;
import com.niit.qgj.common.Result;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "用户管理", description = "用户的增删改查与分页")
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部用户")
    public Result<List<User>> list() { return Result.ok(service.list()); }

    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取用户")
    public Result<User> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "用户不存在"));
    }

    @PostMapping("/create")
    @Operation(summary = "创建用户")
    public Result<User> create(@RequestBody @Valid User user) {
        if (user == null) {
            return Result.fail(400, "请求体不能为空");
        }
        return Result.ok(service.create(user));
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "更新用户")
    public Result<User> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid User user) {
        if (user == null) {
            return Result.fail(400, "请求体不能为空");
        }
        return service.update(id, user).map(Result::ok).orElse(Result.fail(404, "用户不存在"));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "用户不存在");
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户")
    public Result<PageResponse<User>> page(@RequestParam(defaultValue = "0") @Min(0) int page,
                                           @RequestParam(defaultValue = "10") @Min(1) int size) {
        PageResponse<User> pr = service.page(new PageRequest(page, size));
        return Result.ok(pr);
    }
}