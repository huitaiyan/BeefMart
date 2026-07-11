package com.yuanhaoran.controller;

import com.yuanhaoran.service.LogisticsService;
import com.yuanhaoran.config.ControllerTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 物流 API 自动化测试
 */
class LogisticsControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LogisticsService logisticsService;

    @Test
    void getLogisticsCompanies_shouldReturnMap() throws Exception {
        Map<String, String> companies = new HashMap<>();
        companies.put("sf", "顺丰速运");
        companies.put("yt", "圆通速递");
        when(logisticsService.getLogisticsCompanies()).thenReturn(companies);

        mockMvc.perform(get("/logistics/companies").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sf").value("顺丰速运"))
                .andExpect(jsonPath("$.yt").value("圆通速递"));
    }

    @Test
    void queryLogisticsTrace_shouldReturnMap() throws Exception {
        Map<String, Object> trace = new HashMap<>();
        trace.put("company", "顺丰速运");
        trace.put("no", "SF1234567890");
        trace.put("status", "在途");
        when(logisticsService.queryLogisticsTrace(anyString(), anyString())).thenReturn(trace);

        mockMvc.perform(get("/logistics/trace")
                        .param("logisticsCompany", "sf")
                        .param("logisticsNo", "SF1234567890")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("顺丰速运"))
                .andExpect(jsonPath("$.no").value("SF1234567890"));
    }
}
