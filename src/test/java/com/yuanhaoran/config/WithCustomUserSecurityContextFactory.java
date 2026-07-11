package com.yuanhaoran.config;

import com.yuanhaoran.security.user.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 为测试创建包含 CustomUserDetails 的 SecurityContext
 */
public class WithCustomUserSecurityContextFactory implements WithSecurityContextFactory<WithCustomUser> {

    @Override
    public SecurityContext createSecurityContext(WithCustomUser withUser) {
        String[] roles = withUser.roles();
        String rolePrefix = "ROLE_";
        java.util.Collection<org.springframework.security.core.GrantedAuthority> authorities = Arrays.stream(roles)
                .map(r -> rolePrefix + r)
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserDetails userDetails = new CustomUserDetails(
                withUser.userId(),
                withUser.username(),
                "password",
                authorities
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()));
        return context;
    }
}
