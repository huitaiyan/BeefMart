package com.yuanhaoran.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT工具类测试
 */
@SpringBootTest
public class JWTUtilTest {

    @Autowired
    private JWTUtil jwtUtil;

    @Test
    public void testGenerateTokenAndParseToken() {
        // 测试数据
        Long userId = 123L;
        String username = "testuser";
        Integer role = 0;

        // 生成token
        String token = jwtUtil.generateToken(userId, username, role);
        System.out.println("生成的token: " + token);
        assertNotNull(token, "生成的token不能为空");

        // 验证token
        boolean isValid = jwtUtil.validateToken(token);
        assertTrue(isValid, "token验证应该通过");

        // 解析token
        io.jsonwebtoken.Claims claims = jwtUtil.parseToken(token);
        assertNotNull(claims, "解析的claims不能为空");

        // 验证token中的用户信息
        Long parsedUserId = jwtUtil.getUserIdFromToken(token);
        String parsedUsername = jwtUtil.getUsernameFromToken(token);
        Integer parsedRole = jwtUtil.getRoleFromToken(token);

        assertEquals(userId, parsedUserId, "解析的用户ID应该与生成时的一致");
        assertEquals(username, parsedUsername, "解析的用户名应该与生成时的一致");
        assertEquals(role, parsedRole, "解析的角色应该与生成时的一致");

        System.out.println("测试通过: JWT令牌生成和验证功能正常");
        System.out.println("用户ID: " + parsedUserId);
        System.out.println("用户名: " + parsedUsername);
        System.out.println("角色: " + parsedRole);
    }

    @Test
    public void testInvalidToken() {
        // 测试无效token
        String invalidToken = "invalid.token.string";
        boolean isValid = jwtUtil.validateToken(invalidToken);
        assertFalse(isValid, "无效token验证应该失败");

        // 测试解析无效token
        io.jsonwebtoken.Claims claims = jwtUtil.parseToken(invalidToken);
        assertNull(claims, "解析无效token应该返回null");

        System.out.println("测试通过: 无效token验证功能正常");
    }

}
