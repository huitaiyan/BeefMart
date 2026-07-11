package com.yuanhaoran.controller;

import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.service.SystemConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 公开配置 API 自动化测试
 */
class ConfigControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @org.springframework.boot.test.mock.mockito.MockBean
    private SystemConfigService systemConfigService;

    @Test
    void getBasic_shouldReturnBasicConfig() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("site_name", "牛肉销售平台");
        config.put("contact_phone", "400-xxx-xxxx");
        when(systemConfigService.getByKeys(any())).thenReturn(config);

        mockMvc.perform(get("/config/basic").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.site_name").value("牛肉销售平台"))
                .andExpect(jsonPath("$.contact_phone").value("400-xxx-xxxx"));
    }

    @Test
    void getHome_shouldReturnHomeConfig() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("home_title", "首页标题");
        config.put("home_notice", "公告内容");
        when(systemConfigService.getByKeys(any())).thenReturn(config);

        mockMvc.perform(get("/config/home").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.home_title").value("首页标题"));
    }
}
