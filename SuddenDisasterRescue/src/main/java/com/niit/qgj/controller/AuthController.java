package com.niit.qgj.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.qgj.common.Result;
import com.niit.qgj.dao.OauthAccountDao;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.OauthAccount;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.enums.UserStatus;
import com.niit.qgj.entity.enums.UserType;
import com.niit.qgj.wechat.WeChatMpService;
import com.niit.qgj.dto.WxSession;
import com.niit.qgj.sms.SmsCodeService;
import com.niit.qgj.dto.WechatLoginRequest;
import com.niit.qgj.dto.SmsSendRequest;
import com.niit.qgj.dto.SmsLoginRequest;
import com.niit.qgj.dto.PasswordRegisterRequest;
import com.niit.qgj.dto.PasswordLoginRequest;
import com.niit.qgj.dto.RoleBindRequest;
import com.niit.qgj.dto.AdminCreateRequest;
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
@Tag(name = "注册登录集合", description = "用户注册、登录、绑定角色等操作【多渠道】")
public class AuthController {

    private final WeChatMpService weChatMpService;
    private final UserDao userDao;
    private final OauthAccountDao oauthAccountDao;
    private final MessageSource messageSource;
    private final SmsCodeService smsCodeService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${features.login.sms-enabled:false}")
    private boolean smsEnabled;

    @Value("${features.login.wechat-enabled:false}")
    private boolean wechatEnabled;

    public AuthController(WeChatMpService weChatMpService,
                          UserDao userDao,
                          OauthAccountDao oauthAccountDao,
                          MessageSource messageSource,
                          SmsCodeService smsCodeService) {
        this.weChatMpService = weChatMpService;
        this.userDao = userDao;
        this.oauthAccountDao = oauthAccountDao;
        this.messageSource = messageSource;
        this.smsCodeService = smsCodeService;
    }

    // ===================== 微信小程序登录 =====================
    @PostMapping("/wechat/mp/login")
    @Transactional
    public ResponseEntity<Result<Map<String, Object>>> wechatMpLogin(@RequestBody @Valid WechatLoginRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!wechatEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Result.fail(503, msg(locale, "auth.provider_disabled")));
        }
        if (!StringUtils.hasText(req.getJsCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "auth.js_code_missing")));
        }
        WxSession s;
        try {
            s = weChatMpService.jscode2session(req.getJsCode());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Result.fail(502, msg(locale, "auth.wechat_exchange_failed")));
        }
        String provider = "WECHAT_MP";
        Optional<OauthAccount> exist = oauthAccountDao.findByProviderAndOpenId(provider, s.getOpenId());
        User loginUser;
        if (exist.isPresent()) {
            OauthAccount oa = exist.get();
            oa.setSessionKey(s.getSessionKey());
            oauthAccountDao.update(oa);
            loginUser = oa.getUser();
        } else {
            // 创建新用户并绑定 OAuth 账户
            String username = "wx_" + s.getOpenId();
            String randomPass = passwordEncoder.encode(UUID.randomUUID().toString());
            User newUser = User.builder()
                    .username(username)
                    .nickname("微信用户")
                    .phone(null)
                    .email(null)
                    .passwordHash(randomPass)
                    .userType(UserType.用户)
                    .status(UserStatus.正常可用)
                    .build();
            int n1 = userDao.insert(newUser);
            OauthAccount oa = OauthAccount.builder()
                    .user(newUser)
                    .provider(provider)
                    .openId(s.getOpenId())
                    .unionId(s.getUnionId())
                    .sessionKey(s.getSessionKey())
                    .build();
            int n2 = oauthAccountDao.insert(oa);
            if (n1 <= 0 || n2 <= 0) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Result.fail(500, msg(locale, "创建用户失败")));
            }
            loginUser = newUser;
        }

        if (loginUser.getStatus() == UserStatus.已禁用) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Result.fail(403, msg(locale, "auth.user_disabled")));
        }

        StpUtil.login(loginUser.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> payload1 = new LinkedHashMap<>();
        payload1.put("tokenName", tokenInfo.getTokenName());
        payload1.put("tokenValue", tokenInfo.getTokenValue());
        payload1.put("userId", loginUser.getId());
        payload1.put("role", loginUser.getUserType().name().toLowerCase());
        return ResponseEntity.ok(Result.ok(payload1));
    }

    // ===================== 短信验证码发送/登录 =====================

    @PostMapping("/sms/send")
    public ResponseEntity<Result<Void>> sendSms(@RequestBody @Valid SmsSendRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!smsEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Result.fail(503, msg(locale, "auth.provider_disabled")));
        }
        if (!StringUtils.hasText(req.getCountryCode()) || !StringUtils.hasText(req.getPhone())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "auth.phone_missing")));
        }
        if (!smsCodeService.canSend(req.getCountryCode(), req.getPhone())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Result.fail(429, msg(locale, "auth.sms_too_frequent")));
        }
        String scene = req.getScene() == null ? "login" : req.getScene();
        smsCodeService.sendCode(req.getCountryCode(), req.getPhone(), scene);
        return ResponseEntity.ok(Result.ok());
    }

    @PostMapping("/sms/login")
    @Transactional
    public ResponseEntity<Result<Map<String, Object>>> smsLogin(@RequestBody @Valid SmsLoginRequest req) {
        Locale locale = LocaleContextHolder.getLocale();
        if (!smsEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Result.fail(503, msg(locale, "auth.provider_disabled")));
        }
        boolean ok = smsCodeService.verifyCode(req.getCountryCode(), req.getPhone(), req.getCode());
        if (!ok) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(400, msg(locale, "auth.invalid_sms_code")));
        }
        // 找用户，不存在则创建普通用户
        Optional<User> ou = userDao.findByPhone(req.getCountryCode() + req.getPhone());
        User u;
        if (ou.isPresent()) {
            u = ou.get();
            if (u.getStatus() == UserStatus.已禁用) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Result.fail(403, msg(locale, "auth.user_disabled")));
            }
        } else {
            String username = "u_" + UUID.randomUUID().toString().substring(0, 8);
            User newUser = User.builder()
                    .username(username)
                    .nickname("手机用户")
                    .phone(req.getCountryCode() + req.getPhone())
                    .email(null)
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
        Map<String, Object> payload2 = new LinkedHashMap<>();
        payload2.put("tokenName", tokenInfo.getTokenName());
        payload2.put("tokenValue", tokenInfo.getTokenValue());
        payload2.put("userId", u.getId());
        payload2.put("role", u.getUserType().name().toLowerCase());
        return ResponseEntity.ok(Result.ok(payload2));
    }


    // ===================== 密码注册与登录 =====================
    @PostMapping("/password/register")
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
            return Result.fail(409, msg(locale, "改手机号已绑定别的账户"));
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

    // ===================== 管理员创建（受配置 key 保护） =====================
    @PostMapping("/admin/create")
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

    // ===================== 管理员创建并登录 =====================
    @PostMapping("/admin/register-login")
    @Operation(summary = "管理员注册并登录（单接口原子化）")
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

        // 直接登录并返回 token 信息
        StpUtil.login(u.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Map<String, Object> token = new LinkedHashMap<>();
        token.put("tokenName", tokenInfo.getTokenName());
        token.put("tokenValue", tokenInfo.getTokenValue());
        token.put("userId", u.getId());
        token.put("role", u.getUserType().name().toLowerCase());
        return Result.ok(token);
    }

    // ===================== 角色绑定（志愿者/队伍） =====================
    @SaCheckLogin
    @PostMapping("/roles/bind-volunteer")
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
