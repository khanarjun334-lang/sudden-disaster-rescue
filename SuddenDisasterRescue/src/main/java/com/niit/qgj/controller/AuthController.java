package com.niit.qgj.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.qgj.common.Result;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.enums.UserStatus;
import com.niit.qgj.entity.enums.UserType;
import com.niit.qgj.dto.PasswordRegisterRequest;
import com.niit.qgj.dto.PasswordLoginRequest;
import com.niit.qgj.dto.RoleBindRequest;
import com.niit.qgj.dto.AdminCreateRequest;
import com.niit.qgj.dto.EmailRegisterRequest;
import com.niit.qgj.dto.EmailResetPasswordRequest;
import com.niit.qgj.dto.EmailSendRequest;
import com.niit.qgj.email.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import javax.validation.Valid;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Validated
@Tag(name = "注册登录", description = "用户注册、登录、绑定角色等操作")
public class AuthController {

    private final UserDao userDao;
    private final MessageSource messageSource;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserDao userDao,
                          MessageSource messageSource,
                          EmailService emailService) {
        this.userDao = userDao;
        this.messageSource = messageSource;
        this.emailService = emailService;
    }

    // ===================== 邮箱验证码发送/注册/重置密码 =====================

    @PostMapping("/email/send")
    @Operation(summary = "发送邮箱验证码")
    public ResponseEntity<Result<Void>> sendEmailCode(@RequestBody @Valid EmailSendRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!emailService.canSendCode(req.getEmail())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Result.fail(429, msg(locale, "发送验证码过于频繁，请稍后再试")));
        }
        String scene = req.getScene() == null ? "register" : req.getScene();
        boolean sent = emailService.sendVerificationCode(req.getEmail(), scene);
        if (!sent) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.fail(500, msg(locale, "验证码发送失败")));
        }
        return ResponseEntity.ok(Result.ok());
    }

    @PostMapping("/email/register")
    @Operation(summary = "邮箱验证码注册")
    @Transactional
    public ResponseEntity<Result<Map<String, Object>>> emailRegister(@RequestBody @Valid EmailRegisterRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        // 验证邮箱验证码
        if (!emailService.verifyCode(req.getEmail(), req.getEmailCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "验证码错误或已过期")));
        }
        String username = req.getUsername().trim();
        String nickname = StringUtils.hasText(req.getNickname()) ? req.getNickname().trim() : username;
        String email = req.getEmail().trim();
        // 检查用户名和邮箱是否已存在
        if (userDao.findByUsername(username).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Result.fail(409, msg(locale, "用户名已存在")));
        }
        if (userDao.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Result.fail(409, msg(locale, "该邮箱已绑定其他账号")));
        }
        // 创建用户
        User u = User.builder()
                .username(username)
                .nickname(nickname)
                .phone(null)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .userType(UserType.用户)
                .status(UserStatus.正常可用)
                .build();
        int n = userDao.insert(u);
        if (n <= 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.fail(500, msg(locale, "注册失败")));
        }
        // 注册成功后自动登录
        StpUtil.login(u.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> token = new LinkedHashMap<>();
        token.put("tokenName", tokenInfo.getTokenName());
        token.put("tokenValue", tokenInfo.getTokenValue());
        token.put("userId", u.getId());
        token.put("role", u.getUserType().name().toLowerCase());
        return ResponseEntity.ok(Result.ok(token));
    }

    @PostMapping("/email/reset-password")
    @Operation(summary = "邮箱验证码重置密码")
    @Transactional
    public ResponseEntity<Result<Void>> emailResetPassword(@RequestBody @Valid EmailResetPasswordRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        // 验证邮箱验证码
        if (!emailService.verifyCode(req.getEmail(), req.getEmailCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "验证码错误或已过期")));
        }
        // 查找用户
        Optional<User> ou = userDao.findByEmail(req.getEmail());
        if (!ou.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.fail(404, msg(locale, "该邮箱未绑定任何账号")));
        }
        User u = ou.get();
        // 更新密码
        u.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userDao.update(u);
        return ResponseEntity.ok(Result.ok());
    }

    @PostMapping("/email/login")
    @Operation(summary = "邮箱验证码登录")
    @Transactional
    public ResponseEntity<Result<Map<String, Object>>> emailLogin(@RequestBody Map<String, String> req) {
        Locale locale = LocaleContextHolder.getLocale();
        String email = req.get("email");
        String code = req.get("code");
        if (!StringUtils.hasText(email) || !StringUtils.hasText(code)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "邮箱和验证码不能为空")));
        }
        // 验证邮箱验证码
        if (!emailService.verifyCode(email, code)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "验证码错误或已过期")));
        }
        // 查找用户
        Optional<User> ou = userDao.findByEmail(email);
        User u;
        if (ou.isPresent()) {
            u = ou.get();
            if (u.getStatus() == UserStatus.已禁用) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Result.fail(403, msg(locale, "账号被禁用，请联系管理员")));
            }
        } else {
            // 邮箱不存在则自动创建用户
            String username = "email_" + UUID.randomUUID().toString().substring(0, 8);
            User newUser = User.builder()
                    .username(username)
                    .nickname("邮箱用户")
                    .phone(null)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .userType(UserType.用户)
                    .status(UserStatus.正常可用)
                    .build();
            int n = userDao.insert(newUser);
            if (n <= 0) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Result.fail(500, msg(locale, "创建用户失败")));
            }
            u = newUser;
        }
        StpUtil.login(u.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> token = new LinkedHashMap<>();
        token.put("tokenName", tokenInfo.getTokenName());
        token.put("tokenValue", tokenInfo.getTokenValue());
        token.put("userId", u.getId());
        token.put("role", u.getUserType().name().toLowerCase());
        return ResponseEntity.ok(Result.ok(token));
    }

    // ===================== 密码注册与登录 =====================
    @PostMapping("/password/register")
    @Operation(summary = "密码注册")
    @Transactional
    public Result<User> passwordRegister(@RequestBody @Valid PasswordRegisterRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        String username = req.getUsername().trim();
        String nickname = StringUtils.hasText(req.getNickname()) ? req.getNickname().trim() : username;
        String phone = StringUtils.hasText(req.getPhone()) ? req.getPhone().trim() : null;
        String email = StringUtils.hasText(req.getEmail()) ? req.getEmail().trim() : null;
        if (userDao.findByUsername(username).isPresent()) {
            return Result.fail(409, msg(locale, "用户名已存在"));
        }
        if (StringUtils.hasText(phone) && userDao.findByPhone(phone).isPresent()) {
            return Result.fail(409, msg(locale, "该手机号已绑定别的账户"));
        }
        if (StringUtils.hasText(email) && userDao.findByEmail(email).isPresent()) {
            return Result.fail(409, msg(locale, "该邮箱已绑定别的账号"));
        }
        User u = User.builder()
                .username(username)
                .nickname(nickname)
                .phone(phone)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .userType(UserType.用户)
                .status(UserStatus.正常可用)
                .build();
        int n = userDao.insert(u);
        if (n <= 0) {
            return Result.fail(500, msg(locale, "注册失败"));
        }
        return Result.ok(u);
    }

    @PostMapping("/password/login")
    @Operation(summary = "密码登录")
    public ResponseEntity<Result<Map<String, Object>>> passwordLogin(@RequestBody @Valid PasswordLoginRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        Optional<User> ou = userDao.findByLogin(req.getLogin());
        if (!ou.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.fail(404, msg(locale, "用户名不存在")));
        }
        User u = ou.get();
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Result.fail(401, msg(locale, "密码错误")));
        }
        if (u.getStatus() == UserStatus.已禁用) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Result.fail(403, msg(locale, "账号被禁用、请联系管理员申诉")));
        }
        StpUtil.login(u.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> token = new LinkedHashMap<>();
        token.put("tokenName", tokenInfo.getTokenName());
        token.put("tokenValue", tokenInfo.getTokenValue());
        token.put("userId", u.getId());
        token.put("role", u.getUserType().name().toLowerCase());
        return ResponseEntity.ok(Result.ok(token));
    }

    // ===================== 退出登录 =====================
    @SaCheckLogin
    @PostMapping("/logout")
    @Operation(summary = "退出登录（当前设备）")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }

    @SaCheckLogin
    @PostMapping("/logout/all")
    @Operation(summary = "退出登录（所有设备会话）")
    public Result<Void> logoutAll() {
        Long uid = StpUtil.getLoginIdAsLong();
        StpUtil.logout(uid);
        return Result.ok();
    }

    // ===================== 管理员创建 =====================
    @PostMapping("/admin/create")
    @Operation(summary = "创建管理员")
    @Transactional
    public Result<User> createAdmin(@RequestBody @Valid AdminCreateRequest req,
                                    @Value("${registration.admin-create-key}") String adminKey) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!adminKey.equals(req.getKey())) {
            return Result.fail(403, msg(locale, "密钥错误"));
        }
        if (userDao.findByUsername(req.getUsername()).isPresent()) {
            return Result.fail(409, msg(locale, "该用户已存在"));
        }
        User u = User.builder()
                .username(req.getUsername())
                .nickname(StringUtils.hasText(req.getNickname()) ? req.getNickname() : req.getUsername())
                .phone(req.getPhone())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .userType(UserType.管理员)
                .status(UserStatus.正常可用)
                .build();
        int n = userDao.insert(u);
        if (n <= 0) {
            return Result.fail(500, msg(locale, "创建管理员失败"));
        }
        return Result.ok(u);
    }

    @PostMapping("/admin/register-login")
    @Operation(summary = "管理员注册并登录")
    @Transactional
    public Result<Map<String, Object>> createAdminAndLogin(@RequestBody @Valid AdminCreateRequest req,
                                                           @Value("${registration.admin-create-key}") String adminKey) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!adminKey.equals(req.getKey())) {
            return Result.fail(403, msg(locale, "密钥错误"));
        }
        if (userDao.findByUsername(req.getUsername()).isPresent()) {
            return Result.fail(409, msg(locale, "该用户名已存在"));
        }
        User u = User.builder()
                .username(req.getUsername())
                .nickname(StringUtils.hasText(req.getNickname()) ? req.getNickname() : req.getUsername())
                .phone(req.getPhone())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .userType(UserType.管理员)
                .status(UserStatus.正常可用)
                .build();
        int n = userDao.insert(u);
        if (n <= 0) {
            return Result.fail(500, msg(locale, "创建管理员失败"));
        }
        StpUtil.login(u.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> token = new LinkedHashMap<>();
        token.put("tokenName", tokenInfo.getTokenName());
        token.put("tokenValue", tokenInfo.getTokenValue());
        token.put("userId", u.getId());
        token.put("role", u.getUserType().name().toLowerCase());
        return Result.ok(token);
    }

    // ===================== 角色绑定 =====================
    @SaCheckLogin
    @PostMapping("/roles/bind-volunteer")
    @Operation(summary = "绑定志愿者角色")
    public Result<Void> bindVolunteer(@RequestBody @Valid RoleBindRequest req,
                                      @Value("${registration.volunteer-code}") String volunteerCode) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!volunteerCode.equals(req.getCode())) {
            return Result.fail(403, msg(locale, "密钥错误"));
        }
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) return Result.fail(404, msg(locale, "用户名不存在"));
        User u = ou.get();
        u.setUserType(UserType.志愿者);
        userDao.update(u);
        return Result.ok();
    }

    @SaCheckLogin
    @PostMapping("/roles/bind-team-member")
    @Operation(summary = "绑定队伍成员角色")
    public Result<Void> bindTeamMember(@RequestBody @Valid RoleBindRequest req,
                                       @Value("${registration.team-member-code}") String teamCode) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!teamCode.equals(req.getCode())) {
            return Result.fail(403, msg(locale, "密钥错误"));
        }
        Long uid = StpUtil.getLoginIdAsLong();
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) return Result.fail(404, msg(locale, "用户不存在"));
        User u = ou.get();
        u.setUserType(UserType.队伍成员);
        userDao.update(u);
        return Result.ok();
    }

    private String msg(Locale locale, String code) {
        return messageSource.getMessage(code, null, code, locale);
    }
}
