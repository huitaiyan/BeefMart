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
@DisplayName("A3: 购物车->下单->支付链路测试")
class CartOrderPaymentIntegrationTest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    private static Long cancelOrderId;
    private static Long receiptOrderId;

    @Test @Order(1) @DisplayName("浏览商品列表")
    void step1_browse() throws Exception {
        mockMvc.perform(get("/product/page").param("page","1").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.records").isArray());
        mockMvc.perform(get("/product/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("澳洲和牛M9牛排"));
    }

    @Test @Order(2) @DisplayName("加入购物车")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step2_addToCart() throws Exception {
        mockMvc.perform(post("/cart/add")
                .param("productId", "2").param("skuId", "3").param("quantity", "3"))
                .andExpect(status().isOk());
    }

    @Test @Order(3) @DisplayName("查看购物车")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step3_viewCart() throws Exception {
        mockMvc.perform(get("/cart/list"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test @Order(4) @DisplayName("创建订单(含优惠券)")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step4_createOrder() throws Exception {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", 2); item.put("skuId", 3); item.put("quantity", 4);
        Map<String, Object> body = new HashMap<>();
        body.put("addressId", 1); body.put("items", Collections.singletonList(item));
        body.put("paymentMethod", "alipay"); body.put("couponId", 1);
        body.put("remark", "A3集成测试");
        String resp = mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("待付款"))
                .andReturn().getResponse().getContentAsString();
        cancelOrderId = objectMapper.readTree(resp).get("id").asLong();
    }

    @Test @Order(5) @DisplayName("查看订单详情")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step5_getOrderDetail() throws Exception {
        mockMvc.perform(get("/order/" + cancelOrderId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("待付款"));
    }

    @Test @Order(6) @DisplayName("查看订单列表")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step6_getOrderList() throws Exception {
        mockMvc.perform(get("/order/list").param("page","1").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.records").isArray());
    }

    @Test @Order(7) @DisplayName("取消订单")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step7_cancelOrder() throws Exception {
        mockMvc.perform(put("/order/" + cancelOrderId + "/cancel")).andExpect(status().isOk());
        mockMvc.perform(get("/order/" + cancelOrderId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("已取消"));
    }

    @Test @Order(8) @DisplayName("重新创建订单")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step8_recreate() throws Exception {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", 3); item.put("skuId", 5); item.put("quantity", 2);
        Map<String, Object> body = new HashMap<>();
        body.put("addressId", 1); body.put("items", Collections.singletonList(item));
        body.put("paymentMethod", "alipay"); body.put("remark", "收货测试");
        String resp = mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        receiptOrderId = objectMapper.readTree(resp).get("id").asLong();
    }

    @Test @Order(9) @DisplayName("模拟支付")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step9_pay() throws Exception {
        mockMvc.perform(put("/order/" + receiptOrderId + "/update-status-to-paid")).andExpect(status().isOk());
    }

    @Test @Order(10) @DisplayName("商家发货")
    @WithCustomUser(userId = 4L, username = "merchant", roles = "MERCHANT")
    void step10_ship() throws Exception {
        Map<String, String> s = new HashMap<>();
        s.put("logisticsCompany","顺丰速运"); s.put("logisticsNo","SF1234567890");
        s.put("expressStation","北京网点"); s.put("shipperName","老张");
        s.put("shipperPhone","13800000200"); s.put("shipperAddress","北京冷库中心");
        mockMvc.perform(put("/order/admin/" + receiptOrderId + "/ship")
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(s)))
                .andExpect(status().isOk());
    }

    @Test @Order(11) @DisplayName("确认收货")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void step11_confirm() throws Exception {
        mockMvc.perform(put("/order/" + receiptOrderId + "/confirm")).andExpect(status().isOk());
        mockMvc.perform(get("/order/" + receiptOrderId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statusText").value("待评价"));
    }
}