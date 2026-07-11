package com.yuanhaoran.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("E1: 消费者完整购物旅程E2E")
class ConsumerJourneyE2ETest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    private static Long journeyOrderId;

    @Test @Order(1) @DisplayName("1-浏览商品")
    void e1_browse() throws Exception {
        mockMvc.perform(get("/product/page").param("page","1").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.records").isArray());
        mockMvc.perform(get("/product/1")).andExpect(status().isOk());
        mockMvc.perform(get("/product/hot").param("limit","5")).andExpect(status().isOk());
    }

    @Test @Order(2) @DisplayName("2-小王加购")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void e2_cart() throws Exception {
        mockMvc.perform(post("/cart/add")
                .param("productId","1").param("skuId","1").param("quantity","1"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/cart/list"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test @Order(3) @DisplayName("3-创建订单")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void e3_order() throws Exception {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", 1); item.put("skuId", 1); item.put("quantity", 1);
        Map<String, Object> body = new HashMap<>();
        body.put("addressId", 1); body.put("items", Collections.singletonList(item));
        body.put("paymentMethod", "alipay"); body.put("couponId", 1);
        body.put("remark", "周末大餐");
        String resp = mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("待付款"))
                .andReturn().getResponse().getContentAsString();
        journeyOrderId = objectMapper.readTree(resp).get("id").asLong();
    }

    @Test @Order(4) @DisplayName("4-模拟支付")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void e4_pay() throws Exception {
        mockMvc.perform(put("/order/" + journeyOrderId + "/update-status-to-paid"))
                .andExpect(status().isOk());
    }

    @Test @Order(5) @DisplayName("5-商家发货")
    @WithCustomUser(userId = 4L, username = "merchant", roles = "MERCHANT")
    void e5_ship() throws Exception {
        Map<String, String> s = new HashMap<>();
        s.put("logisticsCompany","顺丰速运"); s.put("logisticsNo","SF9988776655");
        s.put("expressStation","北京冷库"); s.put("shipperName","老张");
        s.put("shipperPhone","13800000200"); s.put("shipperAddress","北京冷库中心");
        mockMvc.perform(put("/order/admin/" + journeyOrderId + "/ship")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(s)))
                .andExpect(status().isOk());
    }

    @Test @Order(6) @DisplayName("6-确认收货")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void e6_confirm() throws Exception {
        mockMvc.perform(put("/order/" + journeyOrderId + "/confirm")).andExpect(status().isOk());
        mockMvc.perform(get("/order/" + journeyOrderId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("待评价"));
    }

    @Test @Order(7) @DisplayName("7-订单已完成") @WithCustomUser(userId = 1L, username = "consumer", roles = "USER") void e7_done() throws Exception { mockMvc.perform(get("/order/" + journeyOrderId)).andExpect(status().isOk()); }

    @Test @Order(8) @DisplayName("8-管理员看统计")
    @WithCustomUser(userId = 3L, username = "admin", roles = "ADMIN")
    void e8_admin() throws Exception {
        mockMvc.perform(get("/admin/stats/overview")).andExpect(status().isOk());
    }

    @Test @Order(9) @DisplayName("9-商家看订单")
    @WithCustomUser(userId = 4L, username = "merchant", roles = "MERCHANT")
    void e9_merchant() throws Exception {
        mockMvc.perform(get("/order/admin/list").param("page","1").param("size","10"))
                .andExpect(status().isOk());
    }
}