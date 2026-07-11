package com.yuanhaoran.controller.admin;

import com.yuanhaoran.service.NotificationService;
import com.yuanhaoran.service.SystemConfigService;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 管理员-系统配置 API 自动化测试
 */
class AdminSystemConfigControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SystemConfigService systemConfigService;

    @MockBean
    private NotificationService notificationService;

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getBasic_shouldReturnBasicConfig() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("site_name", "牛肉销售平台");
        when(systemConfigService.getByKeys(any())).thenReturn(config);

        mockMvc.perform(get("/admin/config/basic").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.site_name").value("牛肉销售平台"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void putBasic_shouldReturnOk() throws Exception {
        doNothing().when(systemConfigService).setBatch(any());

        String body = "{\"site_name\":\"新站点名\"}";
        mockMvc.perform(put("/admin/config/basic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getHome_shouldReturnHomeConfig() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("home_title", "首页");
        when(systemConfigService.getByKeys(any())).thenReturn(config);

        mockMvc.perform(get("/admin/config/home").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.home_title").value("首页"));
    }
}
