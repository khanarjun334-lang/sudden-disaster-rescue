package com.niit.qgj.controller;

import com.niit.qgj.common.PageRequest;
import com.niit.qgj.common.PageResponse;
import com.niit.qgj.common.Result;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.UserService;
import com.niit.qgj.storage.LocalStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "用户管理", description = "用户的增删改查与分页")
public class UserController {
    private final UserService service;
    private final LocalStorageService storage;

    public UserController(UserService service, LocalStorageService storage) { this.service = service; this.storage = storage; }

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
    @Operation(summary = "更新用户（支持部分字段）")
    public Result<User> update(@PathVariable @NotNull @Positive Long id, @RequestBody Map<String, Object> patch) {
        if (patch == null || patch.isEmpty()) {
            return Result.fail(400, "请求体不能为空");
        }
        return service.get(id).map(u -> {
            Object v;
            if ((v = patch.get("username")) != null) u.setUsername(String.valueOf(v));
            if ((v = patch.get("nickname")) != null) u.setNickname(String.valueOf(v));
            if ((v = patch.get("phone")) != null) u.setPhone(String.valueOf(v));
            if ((v = patch.get("email")) != null) u.setEmail(String.valueOf(v));
            if ((v = patch.get("avatarUrl")) != null) u.setAvatarUrl(String.valueOf(v));
            if ((v = patch.get("userType")) != null) {
                try { u.setUserType(com.niit.qgj.entity.enums.UserType.valueOf(String.valueOf(v))); } catch (Exception ignored) {}
            }
            if ((v = patch.get("status")) != null) {
                try { u.setStatus(com.niit.qgj.entity.enums.UserStatus.valueOf(String.valueOf(v))); } catch (Exception ignored) {}
            }
            return service.update(id, u).map(Result::ok).orElse(Result.fail(500, "更新失败"));
        }).orElse(Result.fail(404, "用户不存在"));
    }

    @PostMapping(value = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传用户头像并更新头像地址")
    public Result<String> uploadAvatar(@PathVariable @NotNull @Positive Long id, @RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty()) { return Result.fail(400, "文件不能为空"); }
        return service.get(id).map(u -> {
            try {
                String url = storage.saveImage(file);
                u.setAvatarUrl(url);
                return service.update(id, u)
                        .map(x -> Result.ok(url))
                        .orElseGet(() -> Result.<String>fail(500, "更新头像失败"));
            } catch (IllegalArgumentException e) { return Result.<String>fail(400, e.getMessage()); }
            catch (Exception e) { return Result.<String>fail(500, "上传失败"); }
        }).orElse(Result.<String>fail(404, "用户不存在"));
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