package com.yuanhaoran.controller;

import com.yuanhaoran.entity.Address;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 地址 API 自动化测试
 */
class AddressControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddressService addressService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void addAddress_shouldReturnAddress() throws Exception {
        Address addr = new Address();
        addr.setId(1L);
        addr.setUserId(1L);
        addr.setConsignee("张三");
        addr.setPhone("13800138000");
        addr.setProvince("北京市");
        addr.setCity("北京市");
        addr.setDistrict("朝阳区");
        addr.setDetailAddress("某某街道1号");
        when(addressService.addAddress(eq(1L), any())).thenReturn(addr);

        String body = "{\"name\":\"张三\",\"phone\":\"13800138000\",\"province\":\"北京市\",\"city\":\"北京市\",\"district\":\"朝阳区\",\"detail\":\"某某街道1号\"}";
        mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.consignee").value("张三"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getAddressList_shouldReturnList() throws Exception {
        when(addressService.getAddressList(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/address").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void setDefaultAddress_shouldReturnOk() throws Exception {
        when(addressService.setDefaultAddress(1L, 1L)).thenReturn(true);

        mockMvc.perform(put("/address/1/default"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
