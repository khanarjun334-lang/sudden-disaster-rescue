package com.niit.qgj.security;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.exception.NotLoginException;
import com.niit.qgj.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

@Configuration
public class SaTokenConfig {

    /**
     * 全局 Sa-Token 过滤器配置：
     * - 放行 /api/auth/** 登录与注册接口（控制器基路径为 /api/auth）
     * - 统一未登录/权限不足响应格式
     * - 开启 token 自动续期已在 application.yml 配置
     */
    @Bean
    public SaServletFilter saServletFilter() {
        return new SaServletFilter()
                // 过滤全部请求
                .addInclude("/**")
                // 放行登录注册与 OpenAPI 文档
                .addExclude("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/doc.html", "/ws/**", "/uploads/**", "/api/files/view/**")
                // 鉴权：除放行路径外，要求已登录
                .setAuth(obj -> {
                    SaRouter.match("/**")
                            .notMatch("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/doc.html", "/ws/**", "/uploads/**", "/api/files/view/**")
                            .check(r -> StpUtil.checkLogin());
                })
                // 统一异常响应，提示需要先登录
                .setError(e -> {
                    HttpServletResponse resp = (HttpServletResponse) SaHolder.getResponse().getSource();
                    resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    resp.setContentType("application/json;charset=UTF-8");
                    String msg;
                    if (e instanceof NotLoginException) {
                        msg = "未登录或登录已过期，请先登录";
                    } else {
                        msg = e.getMessage();
                    }
                    try {
                        return new ObjectMapper().writeValueAsString(Result.fail(401, msg));
                    } catch (Exception ex) {
                        return "{\"success\":false,\"code\":401,\"message\":\"" + msg + "\"}";
                    }
                });
    }
}