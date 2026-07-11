package com.yuanhaoran.controller;

import com.yuanhaoran.service.PaymentService;
import com.yuanhaoran.vo.PaymentVO;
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
 * 支付 API 自动化测试
 */
class PaymentControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void createPayment_shouldReturnPaymentVO() throws Exception {
        PaymentVO vo = new PaymentVO();
        vo.setPaymentNo("PAY001");
        vo.setOrderId(1L);
        when(paymentService.createPayment(eq(1L), eq(1L), eq("alipay"))).thenReturn(vo);

        mockMvc.perform(post("/payment")
                        .param("orderId", "1")
                        .param("paymentMethod", "alipay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentNo").value("PAY001"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getPaymentStatus_shouldReturnStatus() throws Exception {
        when(paymentService.getPaymentStatus("PAY001")).thenReturn(1);

        mockMvc.perform(get("/payment/status/PAY001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.statusText").value("支付成功"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getPaymentHistory_shouldReturnList() throws Exception {
        when(paymentService.listByUserId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/payment/history").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
