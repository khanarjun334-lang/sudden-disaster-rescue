package com.niit.qgj.controller;

import com.niit.qgj.common.PageRequest;
import com.niit.qgj.common.PageResponse;
import com.niit.qgj.common.Result;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.UserService;
import com.niit.qgj.storage.LocalStorageService;
import com.niit.qgj.sms.SmsCodeService;
import com.niit.qgj.dao.UserDao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "用户管理", description = "用户的增删改查与分页")
public class UserController {
    private final UserService service;
    private final LocalStorageService storage;
    private final MessageSource messageSource;
    private final SmsCodeService smsCodeService;
    private final UserDao userDao;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${features.login.sms-enabled:false}")
    private boolean smsEnabled;

    public UserController(UserService service, LocalStorageService storage, MessageSource messageSource, SmsCodeService smsCodeService, UserDao userDao) { this.service = service; this.storage = storage; this.messageSource = messageSource; this.smsCodeService = smsCodeService; this.userDao = userDao; }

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

    @SaCheckLogin
    @PostMapping("/phone/rebind")
    @Operation(summary = "更换手机号（旧/新双验证码）")
    public Result<Void> rebindPhone(@RequestBody Map<String, String> req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!smsEnabled) {
            return Result.fail(503, messageSource.getMessage("auth.provider_disabled", null, "auth.provider_disabled", locale));
        }
        String ccOld = req == null ? null : req.getOrDefault("countryCodeOld", "86");
        String ccNew = req == null ? null : req.getOrDefault("countryCodeNew", "86");
        String oldCode = req == null ? null : req.get("oldCode");
        String newCode = req == null ? null : req.get("newCode");
        String newPhone = req == null ? null : req.get("newPhone");
        if (!StringUtils.hasText(oldCode) || !StringUtils.hasText(newCode) || !StringUtils.hasText(newPhone)) {
            return Result.fail(400, messageSource.getMessage("缺少必要参数", null, "缺少必要参数", locale));
        }
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) {
            return Result.fail(404, messageSource.getMessage("用户不存在", null, "用户不存在", locale));
        }
        User u = ou.get();
        String currentPhone = u.getPhone();
        String localOld = currentPhone == null ? "" : currentPhone.startsWith(ccOld) ? currentPhone.substring(ccOld.length()) : currentPhone;
        boolean okOld = smsCodeService.verifyCode(ccOld, localOld, oldCode);
        boolean okNew = smsCodeService.verifyCode(ccNew, newPhone, newCode);
        if (!okOld || !okNew) {
            return Result.fail(400, messageSource.getMessage("验证码错误或已过期", null, "验证码错误或已过期", locale));
        }
        String newPhoneFull = ccNew + newPhone;
        if (StringUtils.hasText(newPhoneFull) && userDao.findByPhone(newPhoneFull).isPresent()) {
            return Result.fail(409, messageSource.getMessage("该手机号已被绑定", null, "该手机号已被绑定", locale));
        }
        u.setPhone(newPhoneFull);
        userDao.update(u);
        return Result.ok();
    }

    @SaCheckLogin
    @PostMapping("/phone/bind")
    @Operation(summary = "绑定手机号（验证码）")
    public Result<Void> bindPhone(@RequestBody Map<String, String> req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!smsEnabled) {
            return Result.fail(503, messageSource.getMessage("auth.provider_disabled", null, "auth.provider_disabled", locale));
        }
        String cc = req == null ? null : req.getOrDefault("countryCode", "86");
        String phone = req == null ? null : req.get("phone");
        String code = req == null ? null : req.get("code");
        if (!StringUtils.hasText(cc) || !StringUtils.hasText(phone) || !StringUtils.hasText(code)) {
            return Result.fail(400, messageSource.getMessage("缺少必要参数", null, "缺少必要参数", locale));
        }
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) {
            return Result.fail(404, messageSource.getMessage("用户不存在", null, "用户不存在", locale));
        }
        User u = ou.get();
        if (StringUtils.hasText(u.getPhone())) {
            return Result.fail(409, messageSource.getMessage("当前账户已绑定手机号", null, "当前账户已绑定手机号", locale));
        }
        boolean ok = smsCodeService.verifyCode(cc, phone, code);
        if (!ok) {
            return Result.fail(400, messageSource.getMessage("验证码错误或已过期", null, "验证码错误或已过期", locale));
        }
        String full = cc + phone;
        Optional<User> conflict = userDao.findByPhone(full);
        if (conflict.isPresent() && !conflict.get().getId().equals(u.getId())) {
            return Result.fail(409, messageSource.getMessage("该手机号已被绑定", null, "该手机号已被绑定", locale));
        }
        u.setPhone(full);
        userDao.update(u);
        return Result.ok();
    }

    @SaCheckLogin
    @PostMapping("/password/change")
    @Operation(summary = "修改密码（使用旧密码）")
    public Result<Void> changePassword(@RequestBody Map<String, String> req) {
        Locale locale = LocaleContextHolder.getLocale();
        String oldPassword = req == null ? null : req.get("oldPassword");
        String newPassword = req == null ? null : req.get("newPassword");
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.fail(400, messageSource.getMessage("缺少必要参数", null, "缺少必要参数", locale));
        }
        if (newPassword.length() < 6) {
            return Result.fail(400, messageSource.getMessage("新密码长度至少6位", null, "新密码长度至少6位", locale));
        }
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) {
            return Result.fail(404, messageSource.getMessage("用户不存在", null, "用户不存在", locale));
        }
        User u = ou.get();
        if (!passwordEncoder.matches(oldPassword, u.getPasswordHash())) {
            return Result.fail(401, messageSource.getMessage("旧密码错误", null, "旧密码错误", locale));
        }
        u.setPasswordHash(passwordEncoder.encode(newPassword));
        userDao.update(u);
        return Result.ok();
    }

    @PostMapping("/password/reset-by-sms")
    @Operation(summary = "短信验证码重置密码（无需登录）")
    public Result<Void> resetPasswordBySms(@RequestBody Map<String, String> req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!smsEnabled) {
            return Result.fail(503, messageSource.getMessage("auth.provider_disabled", null, "auth.provider_disabled", locale));
        }
        String cc = req == null ? null : req.getOrDefault("countryCode", "86");
        String phone = req == null ? null : req.get("phone");
        String code = req == null ? null : req.get("code");
        String newPassword = req == null ? null : req.get("newPassword");
        if (!StringUtils.hasText(cc) || !StringUtils.hasText(phone) || !StringUtils.hasText(code) || !StringUtils.hasText(newPassword)) {
            return Result.fail(400, messageSource.getMessage("缺少必要参数", null, "缺少必要参数", locale));
        }
        if (newPassword.length() < 6) {
            return Result.fail(400, messageSource.getMessage("新密码长度至少6位", null, "新密码长度至少6位", locale));
        }
        boolean ok = smsCodeService.verifyCode(cc, phone, code);
        if (!ok) {
            return Result.fail(400, messageSource.getMessage("验证码错误或已过期", null, "验证码错误或已过期", locale));
        }
        String fullPhone = cc + phone;
        Optional<User> ou = userDao.findByPhone(fullPhone);
        if (!ou.isPresent()) {
            return Result.fail(404, messageSource.getMessage("用户不存在", null, "用户不存在", locale));
        }
        User u = ou.get();
        u.setPasswordHash(passwordEncoder.encode(newPassword));
        userDao.update(u);
        return Result.ok();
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