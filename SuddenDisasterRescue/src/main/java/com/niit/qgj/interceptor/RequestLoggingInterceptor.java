package com.niit.qgj.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    private static final String ATTR_START_TS = "__REQ_START_TS";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(ATTR_START_TS, System.currentTimeMillis());

        String uri = request.getRequestURI();
        String method = request.getMethod();
        String query = request.getQueryString();
        String ip = request.getRemoteAddr();

        // Log parameters safely, redacting sensitive fields like password
        Map<String, String[]> params = request.getParameterMap();
        Map<String, Object> safeParams = new HashMap<>();
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String[]> e : params.entrySet()) {
                String key = e.getKey();
                if (key.equalsIgnoreCase("password") || key.equalsIgnoreCase("pwd")) {
                    safeParams.put(key, "***");
                } else {
                    safeParams.put(key, Arrays.asList(e.getValue()));
                }
            }
        }

        log.info("REQ {} {}{} from {} params={}",
                method,
                uri,
                (query != null ? ("?" + query) : ""),
                ip,
                safeParams);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Long start = (Long) request.getAttribute(ATTR_START_TS);
        long cost = start != null ? (System.currentTimeMillis() - start) : -1L;
        String uri = request.getRequestURI();
        String method = request.getMethod();
        int status = response.getStatus();

        if (ex != null) {
            log.warn("RES {} {} status={} cost={}ms error={}", method, uri, status, cost, ex.getMessage());
        } else {
            log.info("RES {} {} status={} cost={}ms", method, uri, status, cost);
        }
    }
}