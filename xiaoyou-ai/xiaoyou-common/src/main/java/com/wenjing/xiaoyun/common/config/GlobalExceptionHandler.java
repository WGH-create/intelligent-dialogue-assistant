package com.wenjing.xiaoyun.common.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(
            RuntimeException e, HttpServletResponse response) {
        if (response.isCommitted()) {
            log.error("RuntimeException（响应已提交，无法返回错误页）: {}", e.getMessage(), e);
            return ResponseEntity.ok().build();
        }

        Map<String, String> error = new HashMap<>();
        error.put("message", e.getMessage());

        if ("用户未登录".equals(e.getMessage())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(
            Exception e, HttpServletResponse response) {
        if (response.isCommitted()) {
            log.error("Exception（响应已提交，无法返回错误页）: {}", e.getMessage(), e);
            return ResponseEntity.ok().build();
        }

        log.error("系统内部错误: {}", e.getMessage(), e);
        Map<String, String> error = new HashMap<>();
        error.put("message", "系统繁忙，请稍后再试");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
