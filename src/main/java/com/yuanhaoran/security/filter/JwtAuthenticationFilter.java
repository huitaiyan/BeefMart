package com.yuanhaoran.security.filter;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.utils.JWTUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JWTUtil jwtUtil;

    /**
     * 判断路径是否需要认证（即：没有 token 时是否返回 401）
     * 需要与 SecurityConfig 中的 permitAll() 保持一致
     * @param requestPath 请求路径
     * @return 是否需要认证
     */
    private boolean needsAuthentication(String requestPath) {
        // 以下路径不需要认证，游客可直接访问
        // 管理员/商家路径绝不跳过认证
        if (requestPath.contains("/admin/")) return true;

        return !(
                // === 认证相关 ===
                requestPath.contains("/auth/login") ||
                requestPath.contains("/auth/register") ||
                requestPath.contains("/auth/send-code") ||
                requestPath.contains("/auth/sms-code") ||
                requestPath.contains("/auth/verify-code") ||
                requestPath.contains("/auth/email-code") ||
                requestPath.contains("/auth/forgot-password-reset") ||
                requestPath.contains("/auth/check-username") ||
                // === 商品浏览（首页核心） ===
                requestPath.startsWith("/api/product/") ||
                requestPath.startsWith("/product/") ||
                requestPath.startsWith("/api/category/") ||
                requestPath.startsWith("/category/") ||
                // === 物流查询（公开） ===
                requestPath.contains("/logistics") ||
                // === 优惠券公开接口 ===
                requestPath.contains("/coupons/available") ||
                // === 静态资源 ===
                requestPath.contains("avatars") ||
                requestPath.contains("file") ||
                requestPath.startsWith("/api/file/") ||
                requestPath.endsWith(".png") ||
                requestPath.endsWith(".jpg") ||
                requestPath.endsWith(".jpeg") ||
                requestPath.endsWith(".gif") ||
                requestPath.endsWith(".css") ||
                requestPath.endsWith(".js") ||
                requestPath.endsWith(".ico") ||
                requestPath.endsWith(".html") ||
                requestPath.contains("static") ||
                requestPath.contains("swagger") ||
                requestPath.contains("v3/api-docs") ||
                requestPath.contains("webjars") ||
                requestPath.contains("doc.html") ||
                // === 公共接口 ===
                requestPath.contains("public") ||
                // === 支付回调（外部调用）+ 状态查询（公开） ===
                requestPath.contains("/payment/alipay/") ||
                requestPath.contains("/payment/status/") ||
                // === 测试接口 ===
                requestPath.contains("/test") ||
                // === 配置接口 ===
                requestPath.startsWith("/api/config/") ||
                requestPath.startsWith("/api/avatars/") ||
                requestPath.startsWith("/api/public/") ||
                requestPath.startsWith("/api/file/") ||
                // === 智能客服和公开智能服务 ===
                requestPath.startsWith("/api/smart/chat") ||
                requestPath.startsWith("/api/smart/hot-products") ||
                requestPath.startsWith("/api/smart/slow-moving-products") ||
                requestPath.startsWith("/api/smart/recommendations")
        );
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestPath = request.getRequestURI();

        log.debug("请求路径: {} {}", request.getMethod(), requestPath);

        // ====== 1. 公开路径：不需要 JWT，直接放行 ======
        if (!needsAuthentication(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // ====== 2. 需要认证的路径：检查 JWT ======
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                // 从 token 中获取用户信息并设置认证
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                Integer role = jwtUtil.getRoleFromToken(token);

                UserDetails userDetails = new CustomUserDetails(
                        userId,
                        username,
                        "",
                        Collections.singletonList((GrantedAuthority) () ->
                    role != null && role == 1 ? "ROLE_ADMIN" : (role != null && role == 2 ? "ROLE_MERCHANT" : "ROLE_USER"))
                );

                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);

                log.debug("用户 {} 认证成功", username);
            } else {
                // token 无效
                log.debug("token 无效: {}", requestPath);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"登录已过期，请重新登录\"}");
                return;
            }
        } else {
            // 需要认证但没有 token
            log.debug("未登录访问受保护路径: {}", requestPath);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"请先登录\"}");
            return;
        }

        // 继续过滤链
        filterChain.doFilter(request, response);
    }

}