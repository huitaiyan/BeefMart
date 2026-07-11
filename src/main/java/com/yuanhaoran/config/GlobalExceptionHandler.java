package com.yuanhaoran.config;

import com.yuanhaoran.exception.RateLimitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildResult(HttpStatus.BAD_REQUEST.value(), message, null));
    }

    private static Map<String, Object> buildResult(int code, String message, Map<String, String> errors) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("message", message != null ? message : "服务器内部错误");
        result.put("success", false);
        if (errors != null) {
            result.put("errors", errors);
        }
        return result;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        Map<String, String> errors = bindingResult.getFieldErrors().stream()
            .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (a, b) -> a));
        Map<String, Object> result = buildResult(HttpStatus.BAD_REQUEST.value(), "参数验证失败", errors);
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AssertionError.class)
    public ResponseEntity<Map<String, Object>> handleAssertionError(AssertionError e) {
        return badRequest(e.getMessage() != null ? e.getMessage() : "断言失败");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException e) {
        return badRequest(e.getMessage() != null ? e.getMessage() : "参数错误");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException e) {
        Map<String, Object> result = buildResult(HttpStatus.FORBIDDEN.value(), "权限不足", null);
        return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalStateException(IllegalStateException e) {
        return badRequest(e.getMessage() != null ? e.getMessage() : "状态错误");
    }

    /** 数据库 SQL 语法错误（如缺少 user.status 列）：返回友好提示，便于运维执行迁移脚本 */
    @ExceptionHandler(BadSqlGrammarException.class)
    public ResponseEntity<Map<String, Object>> handleBadSqlGrammar(BadSqlGrammarException e) {
        log.error("SQL 执行异常: {}", e.getMessage());
        String msg = e.getMessage() != null ? e.getMessage() : "数据库 SQL 异常";
        if (msg.contains("Unknown column") && msg.contains("status") && msg.contains("user")) {
            msg = "数据库 user 表缺少 status 列，请执行 docs/add_user_status.sql 中的 ALTER 语句后重启应用";
        }
        Map<String, Object> result = buildResult(HttpStatus.INTERNAL_SERVER_ERROR.value(), msg, null);
        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<Map<String, Object>> handleRateLimit(RateLimitException e) {
        Map<String, Object> result = buildResult(HttpStatus.TOO_MANY_REQUESTS.value(),
                e.getMessage() != null ? e.getMessage() : "请求过于频繁，请稍后再试", null);
        return new ResponseEntity<>(result, HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("全局异常处理: {}", e.getMessage(), e);
        Map<String, Object> result = buildResult(HttpStatus.INTERNAL_SERVER_ERROR.value(),
            e.getMessage() != null ? e.getMessage() : "服务器内部错误", null);
        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
