package com.yuanhaoran.controller;

import com.yuanhaoran.service.PaymentService;
import com.yuanhaoran.vo.PaymentVO;
import com.yuanhaoran.entity.PaymentRecord;
import com.yuanhaoran.security.user.CustomUserDetails;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付控制器
 */
@Slf4j
@RestController
@RequestMapping("/payment")
@Tag(name = "支付管理")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    
    /**
     * 前端支付完成后回跳页面（可配置）。
     * - 默认使用 alipay.return-url（旧配置里通常就是前端 orders 页）
     * - 若未配置或配置成了后端回调地址，则回落到 http://localhost:8081/orders
     */
    @Value("${alipay.frontend-return-url:}")
    private String frontendReturnUrl;
    
    @Value("${alipay.return-url:}")
    private String legacyReturnUrl;

    /**
     * 创建支付
     * @param orderId 订单ID
     * @param paymentMethod 支付方式
     * @return 支付信息
     */
    @PostMapping
    @Operation(summary = "创建支付")
    public ResponseEntity<?> createPayment(
            @RequestParam Long orderId,
            @RequestParam String paymentMethod) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        PaymentVO paymentVO = paymentService.createPayment(orderId, userId, paymentMethod);
        return ResponseEntity.ok(paymentVO);
    }

    /**
     * 支付宝回调
     * @param request 请求
     * @return 回调结果
     */
    @PostMapping("/alipay/notify")
    @Operation(summary = "支付宝回调")
    public String alipayNotify(HttpServletRequest request) {
        try {
            log.info("收到支付宝异步回调请求");
            // 获取回调参数
            Map<String, String> params = new HashMap<>();
            Enumeration<String> parameterNames = request.getParameterNames();
            while (parameterNames.hasMoreElements()) {
                String name = parameterNames.nextElement();
                String value = request.getParameter(name);
                params.put(name, value);
            }

            log.info("支付宝异步回调参数获取成功");
            // 处理回调
            boolean result = paymentService.handlePaymentCallback(params, "alipay");
            log.info("支付宝异步回调处理结果：{}", result);
            return result ? "success" : "failure";
        } catch (Exception e) {
            log.error("处理支付宝异步回调失败：{}", e.getMessage(), e);
            return "failure";
        }
    }

    /**
     * 支付宝返回
     * @param request 请求
     * @return 返回结果
     */
    @GetMapping("/alipay/return")
    @Operation(summary = "支付宝返回")
    public String alipayReturn(HttpServletRequest request) {
        try {
            log.info("收到支付宝同步返回请求");
            // 获取回调参数
            Map<String, String> params = new HashMap<>();
            Enumeration<String> parameterNames = request.getParameterNames();
            while (parameterNames.hasMoreElements()) {
                String name = parameterNames.nextElement();
                String value = request.getParameter(name);
                params.put(name, value);
            }

            log.info("支付宝同步返回参数获取成功");
            // 处理回调
            boolean result = paymentService.handlePaymentCallback(params, "alipay");
            log.info("支付宝同步返回处理结果：{}", result);
            
            // 返回HTML重定向到前端订单页
            String redirectParam = request.getParameter("redirect");
            String target = resolveFrontendRedirectUrl(redirectParam);
            return "<html><head><meta http-equiv=\"refresh\" content=\"0;url=" + target + "\"></head><body></body></html>";
        } catch (Exception e) {
            log.error("处理支付宝同步返回失败：{}", e.getMessage(), e);
            
            // 异常情况下也重定向到订单页面
            String redirectParam = request.getParameter("redirect");
            String target = resolveFrontendRedirectUrl(redirectParam);
            return "<html><head><meta http-equiv=\"refresh\" content=\"0;url=" + target + "\"></head><body></body></html>";
        }
    }
    
    private String resolveFrontendRedirectUrl(String redirectParam) {
        // 无论如何都跳转到8081端口的订单页面
        return "http://localhost:8081/orders";
    }
    
    /**
     * 测试回调接收
     * @param request 请求
     * @return 测试结果
     */
    @GetMapping("/alipay/test-callback")
    @Operation(summary = "测试回调接收")
    public ResponseEntity<?> testAlipayCallback(HttpServletRequest request) {
        // 获取回调参数
        Map<String, String> params = new HashMap<>();
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String name = parameterNames.nextElement();
            String value = request.getParameter(name);
            params.put(name, value);
        }
        
        // 记录测试回调参数
        log.info("测试支付宝回调参数：{}", params);
        
        return ResponseEntity.ok("测试回调接收成功");
    }

    /**
     * 查询支付状态
     * @param paymentNo 支付单号
     * @return 支付状态
     */
    @GetMapping("/status/{paymentNo}")
    @Operation(summary = "查询支付状态")
    public ResponseEntity<?> getPaymentStatus(@PathVariable String paymentNo) {
        Integer status = paymentService.getPaymentStatus(paymentNo);
        String statusText;
        switch (status) {
            case 0:
                statusText = "待支付";
                break;
            case 1:
                statusText = "支付成功";
                break;
            case 2:
                statusText = "支付失败";
                break;
            default:
                statusText = "未知状态";
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", status);
        result.put("statusText", statusText);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取用户支付记录
     * @return 支付记录列表
     */
    @GetMapping("/history")
    @Operation(summary = "获取用户支付记录")
    public ResponseEntity<?> getPaymentHistory() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        List<PaymentRecord> payments = paymentService.listByUserId(userId);
        return ResponseEntity.ok(payments);
    }

}