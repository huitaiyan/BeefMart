package com.yuanhaoran.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import com.yuanhaoran.dto.UserLoginDTO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * A1: 用户认证流程集成测试
 * 测试链路: 注册 -> 登录 -> 获取当前用户 -> 密码错误拦截 -> 已注销拦截 -> 检查用户名
 * 使用 ControllerTestBase 模式 (addFilters=false + @WithCustomUser)
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("A1: 用户认证流程集成测试")
class AuthFlowIntegrationTest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static final String TEST_USERNAME = "autotest_" + System.currentTimeMillis();
    private static final String TEST_PASSWORD = "testPass123";
    private static final String TEST_PHONE = "139" + (System.currentTimeMillis() % 100000000);

    @Test @Order(1) @DisplayName("步骤1 - 注册新用户")
    void step1_register() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", TEST_USERNAME);
        body.put("password", TEST_PASSWORD);
        body.put("name", "自动化测试用户");
        body.put("phone", TEST_PHONE);
        body.put("email", TEST_USERNAME + "@test.com");
        body.put("verificationCode", "ABCD");
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("注册成功"));
    }

    @Test @Order(2) @DisplayName("步骤2 - 重复注册被拒")
    void step2_duplicateFails() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", TEST_USERNAME); body.put("password", TEST_PASSWORD);
        body.put("name", "重复"); body.put("phone", TEST_PHONE);
        body.put("verificationCode", "ABCD");
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(3) @DisplayName("步骤3 - 登录成功")
    void step3_login() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername(TEST_USERNAME); dto.setPassword(TEST_PASSWORD);
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test @Order(4) @DisplayName("步骤4 - 密码错误登录失败")
    void step4_wrongPassword() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername(TEST_USERNAME); dto.setPassword("wrongPassword");
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(5) @DisplayName("步骤5 - 获取当前用户 (/auth/me)")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step5_getCurrentUser() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").isNotEmpty());
    }

    @Test @Order(6) @DisplayName("步骤6 - 已注销用户登录被拒")
    void step6_cancelledUser() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("cancelled_user"); dto.setPassword("password123");
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(7) @DisplayName("步骤7 - 检查用户名可用性")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step7_checkUsername() throws Exception {
        mockMvc.perform(get("/auth/check-username").param("username", "free_user_99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }
}