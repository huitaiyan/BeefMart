package com.yuanhaoran.controller;

import com.yuanhaoran.dto.OrderCreateDTO;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.vo.OrderVO;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 订单 API 自动化测试
 */
class OrderControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private AddressService addressService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void createOrder_withValidBody_shouldReturnOrderVO() throws Exception {
        OrderVO vo = new OrderVO();
        vo.setId(1L);
        vo.setOrderNo("ORD202601300001");
        vo.setStatus(0);
        vo.setActualAmount(BigDecimal.valueOf(199.00));
        when(orderService.createOrder(eq(1L), any(OrderCreateDTO.class))).thenReturn(vo);

        String body = "{\"addressId\":1,\"items\":[{\"productId\":1,\"quantity\":2}],\"paymentMethod\":\"alipay\"}";
        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderNo").value("ORD202601300001"))
                .andExpect(jsonPath("$.status").value(0));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getOrderDetail_shouldReturnOrderVO() throws Exception {
        OrderVO vo = new OrderVO();
        vo.setId(1L);
        vo.setUserId(1L);
        vo.setOrderNo("ORD001");
        when(orderService.getOrderDetail(1L, 1L)).thenReturn(vo);

        mockMvc.perform(get("/order/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderNo").value("ORD001"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getOrderList_shouldReturnPage() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(orderService.getOrderPage(any(), eq(1L), any())).thenReturn(page);

        mockMvc.perform(get("/order/list").param("page", "1").param("size", "10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void cancelOrder_shouldReturnOk() throws Exception {
        when(orderService.cancelOrder(1L, 1L)).thenReturn(true);

        mockMvc.perform(put("/order/1/cancel"))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void confirmReceipt_shouldReturnOk() throws Exception {
        when(orderService.confirmReceipt(1L, 1L)).thenReturn(true);

        mockMvc.perform(put("/order/1/confirm"))
                .andExpect(status().isOk());
    }

    // ---------- 管理员订单管理（支持按单号/用户名模糊查询） ----------

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getAdminOrderList_withoutKeyword_shouldReturnPage() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(orderService.getAdminOrderPage(any(), eq(null), eq(null))).thenReturn(page);

        mockMvc.perform(get("/order/admin/list")
                        .param("page", "1")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(orderService).getAdminOrderPage(any(), eq(null), eq(null));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getAdminOrderList_withKeyword_shouldCallServiceWithFuzzyKeyword() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(orderService.getAdminOrderPage(any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/order/admin/list")
                        .param("page", "1")
                        .param("size", "10")
                        .param("keyword", "ORD2026")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(orderService).getAdminOrderPage(any(), eq(null), eq("ORD2026"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getAdminOrderList_withKeywordByUsername_shouldCallServiceWithKeyword() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(orderService.getAdminOrderPage(any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/order/admin/list")
                        .param("page", "1")
                        .param("size", "10")
                        .param("keyword", "zhangsan")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(orderService).getAdminOrderPage(any(), eq(null), eq("zhangsan"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "admin", roles = "ADMIN")
    void getAdminOrderList_withStatusAndKeyword_shouldCallServiceWithBoth() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(orderService.getAdminOrderPage(any(), eq(1), eq("test"))).thenReturn(page);

        mockMvc.perform(get("/order/admin/list")
                        .param("page", "1")
                        .param("size", "10")
                        .param("status", "1")
                        .param("keyword", "test")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(orderService).getAdminOrderPage(any(), eq(1), eq("test"));
    }
}
