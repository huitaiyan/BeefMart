package com.yuanhaoran.controller;

import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户认证与个人中心 API 自动化测试
 */
class UserControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void register_withValidBody_shouldReturn200AndUser() throws Exception {
        UserVO vo = new UserVO();
        vo.setId(1L);
        vo.setUsername("newuser");
        vo.setName("张三");
        when(userService.register(any())).thenReturn(vo);

        String body = "{\"username\":\"newuser\",\"password\":\"123456\",\"name\":\"张三\",\"phone\":\"13800138000\",\"verificationCode\":\"aB3x\"}";
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("注册成功"))
                .andExpect(jsonPath("$.user.username").value("newuser"));
    }

    @Test
    void register_withInvalidBody_shouldReturn400() throws Exception {
        when(userService.register(any())).thenThrow(new IllegalArgumentException("用户名已存在"));

        String body = "{\"username\":\"exist\",\"password\":\"123456\",\"name\":\"李四\",\"phone\":\"13800138001\",\"verificationCode\":\"aB3x\"}";
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }

    @Test
    void login_withValidCredential_shouldReturn200AndToken() throws Exception {
        when(userService.login(any())).thenReturn("mock-jwt-token");

        String body = "{\"username\":\"testuser\",\"password\":\"123456\"}";
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(header().exists("Authorization"));
    }

    @Test
    void login_withInvalidCredential_shouldReturn400() throws Exception {
        when(userService.login(any())).thenThrow(new IllegalArgumentException("用户名或密码错误"));

        String body = "{\"username\":\"wrong\",\"password\":\"wrong\"}";
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCurrentUser_withoutAuth_shouldReturn401() throws Exception {
        mockMvc.perform(get("/auth/me").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
