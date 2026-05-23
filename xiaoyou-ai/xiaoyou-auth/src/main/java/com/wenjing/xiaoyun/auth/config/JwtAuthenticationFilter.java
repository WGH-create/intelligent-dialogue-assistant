package com.wenjing.xiaoyun.auth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 认证过滤器
 * 每次请求都会经过这里，校验token并设置登录用户信息
 */
@Component // 交给Spring管理
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils; // JWT工具类：生成、解析、校验token

    /**
     * 核心过滤方法：每次请求都会执行
     */
    // 白名单路径，这些请求直接跳过JWT校验
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/auth/",
            "/images/",
            "/doc.html",
            "/swagger-ui/",
            "/v3/api-docs/",
            "/static/",
            "/favicon.ico",
            "/error"
    );
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,   // 请求对象
            HttpServletResponse response, // 响应对象
            FilterChain filterChain       // 过滤链（放行/拦截）
    ) throws ServletException, IOException {

        String uri = request.getRequestURI();

        // 白名单直接跳过
        for (String path : WHITE_LIST) {
            if (uri.startsWith(path)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        // 非白名单才校验 token
        String jwt = parseJwt(request);
        if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
            String username = jwtUtils.getUsernameFromJwtToken(jwt);
            Long userId = jwtUtils.getUserIdFromJwtToken(jwt);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            new ArrayList<>()
                    );

            authentication.setDetails(new UserAuthDetails(userId));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        // 8. 放行请求，继续执行后面的接口
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头 Authorization 中提取 Token
     * 格式：Bearer xxxxxxxx
     */
    private String parseJwt(HttpServletRequest request) {
        // 获取请求头：Authorization
        String headerAuth = request.getHeader("Authorization");

        // 判断不为空 + 以 Bearer 开头
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            // 截取后面的 token 部分（跳过 "Bearer " 7个字符）
            return headerAuth.substring(7);
        }

        // 没有token 返回null
        return null;
    }
}