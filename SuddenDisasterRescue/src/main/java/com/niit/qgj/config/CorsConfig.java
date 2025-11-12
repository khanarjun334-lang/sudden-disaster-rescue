package com.niit.qgj.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许携带认证信息（Authorization、Cookie等）
        config.setAllowCredentials(true);
        // 前端开发源地址（Vite）：http://localhost:5173
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("http://127.0.0.1:5173");
        // 允许所有请求头（包含 Authorization 与自定义 satoken）
        config.addAllowedHeader("*");
        // 允许所有方法（含预检 OPTIONS）
        config.addAllowedMethod("*");
        // 暴露认证相关响应头，便于前端读取
        config.addExposedHeader("Authorization");
        config.addExposedHeader("satoken");
        // 可选：预检缓存 1 小时
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}