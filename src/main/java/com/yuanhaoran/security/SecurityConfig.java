package com.yuanhaoran.security;

import com.yuanhaoran.security.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security配置类
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 密码编码器
     * @return BCryptPasswordEncoder
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     * @param authenticationConfiguration 认证配置
     * @return AuthenticationManager
     * @throws Exception 异常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * 安全过滤器链
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception 异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF
                .csrf().disable()
                // 禁用表单登录
                .formLogin().disable()
                // 禁用HTTP Basic
                .httpBasic().disable()
                // 设置会话管理为无状态
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                // 配置CORS
                .cors().configurationSource(request -> {
                    org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                    List<String> allowedOrigins = new ArrayList<>();
                    allowedOrigins.add("http://localhost:8081");
                    allowedOrigins.add("http://localhost:8082");
                    allowedOrigins.add("http://localhost:8083");
                    allowedOrigins.add("http://localhost:8084");
                    allowedOrigins.add("http://localhost:8085");
                    // localhost. 带点形式（部分环境/浏览器会解析为此）
                    allowedOrigins.add("http://localhost.:8081");
                    allowedOrigins.add("http://localhost.:8082");
                    allowedOrigins.add("http://localhost.:8083");
                    allowedOrigins.add("http://localhost.:8084");
                    allowedOrigins.add("http://localhost.:8085");
                    config.setAllowedOrigins(allowedOrigins);
                    config.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    config.setAllowedHeaders(java.util.Collections.singletonList("*"));
                    config.setExposedHeaders(java.util.Collections.singletonList("Authorization"));
                    config.setAllowCredentials(true);
                    config.setMaxAge(3600L);
                    return config;
                })
                .and()
                // 配置权限规则
                .authorizeRequests()
                // 允许匿名访问的路径（仅限真正无需登录的操作）
                .antMatchers("/coupons/available", "/api/coupons/available").permitAll()
                // 商品浏览、分类查看
                .antMatchers("/product/**", "/api/product/**", "/category/**", "/api/category/**").permitAll()
                // 商品评价（公开查看）
                .antMatchers("/review/product/**", "/api/review/product/**").permitAll()
                // 物流查询（公开）
                .antMatchers("/logistics/**", "/api/logistics/**").permitAll()
                // 用户认证
                .antMatchers("/auth/**").permitAll()
                // 支付宝回调（外部调用，不能要求登录）
                .antMatchers("/payment/alipay/**", "/api/payment/alipay/**").permitAll()
                // 支付状态查询（公开）
                .antMatchers("/payment/status/**", "/api/payment/status/**").permitAll()
                // 智能客服和公开智能服务
                .antMatchers("/smart/chat", "/api/smart/chat", "/smart/hot-products", "/api/smart/hot-products", "/smart/slow-moving-products", "/api/smart/slow-moving-products", "/smart/recommendations", "/api/smart/recommendations").permitAll()
                // 公开配置、文件、静态资源
                .antMatchers("/config/**", "/api/config/**").permitAll()
                .antMatchers("/api/avatars/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/api/file/**", "/file/**").permitAll()
                // Swagger 文档
                .antMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/webjars/**", "/doc.html").permitAll()
                // 测试接口
                .antMatchers("/test/**").permitAll()
                // 静态资源文件
                .antMatchers("/**/*.png", "/**/*.jpg", "/**/*.jpeg", "/**/*.gif", "/**/*.css", "/**/*.js").permitAll()
                // 管理员、商家可访问后台
                .antMatchers("/admin/**").access("hasAnyRole('ADMIN','MERCHANT')")
                // 其他路径需要认证
                .anyRequest().authenticated();

        // 添加JWT认证过滤器
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}