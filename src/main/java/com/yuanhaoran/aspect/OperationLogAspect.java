package com.yuanhaoran.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yuanhaoran.annotation.OperationLog;
import com.yuanhaoran.mapper.OperationLogMapper;
import com.yuanhaoran.security.user.CustomUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Date;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogMapper operationLogMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(com.yuanhaoran.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);

        String module = annotation.module();
        String description = annotation.description();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        // 获取请求参数
        String params = "";
        try {
            Object[] args = joinPoint.getArgs();
            params = objectMapper.writeValueAsString(args);
            if (params.length() > 2000) {
                params = params.substring(0, 2000) + "...";
            }
        } catch (Exception e) {
            params = "参数序列化失败";
        }

        // 获取用户信息
        Long userId = null;
        String username = null;
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
                CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
                userId = userDetails.getUserId();
                username = userDetails.getUsername();
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败: {}", e.getMessage());
        }

        // 获取请求IP
        String ip = getClientIp();

        Object result = null;
        int status = 1; // 1-成功
        String errorMsg = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            status = 0; // 0-失败
            errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 1000) {
                errorMsg = errorMsg.substring(0, 1000);
            }
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;

            // 异步保存日志
            try {
                com.yuanhaoran.entity.OperationLog logEntity = new com.yuanhaoran.entity.OperationLog();
                logEntity.setUserId(userId);
                logEntity.setUsername(username);
                logEntity.setModule(module);
                logEntity.setDescription(description);
                logEntity.setMethod(className + "." + methodName);
                logEntity.setParams(params);
                logEntity.setIp(ip);
                logEntity.setCostTime(costTime);
                logEntity.setStatus(status);
                logEntity.setErrorMsg(errorMsg);
                logEntity.setCreateTime(new Date());

                operationLogMapper.insert(logEntity);
            } catch (Exception e) {
                log.error("保存操作日志失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return "unknown";
            }
            HttpServletRequest request = attributes.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            // 多个代理时取第一个
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip;
        } catch (Exception e) {
            return "unknown";
        }
    }
}
