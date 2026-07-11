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
@DisplayName("S2: 数据权限隔离安全测试")
class DataIsolationSecurityTest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    private static Long xiaoWangOrderId;

    @Test @Order(1) @DisplayName("小王加购")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void t1_cart() throws Exception {
        mockMvc.perform(post("/cart/add")
                .param("productId","1").param("skuId","1").param("quantity","2"))
                .andExpect(status().isOk());
    }

    @Test @Order(2) @DisplayName("小李购物车为空")
    @WithCustomUser(userId = 2L, username = "consumer2", roles = "USER")
    void t2_otherCart() throws Exception {
        mockMvc.perform(get("/cart/list"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test @Order(3) @DisplayName("小王购物车有商品")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void t3_ownCart() throws Exception {
        mockMvc.perform(get("/cart/list"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test @Order(4) @DisplayName("小王创建订单")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void t4_order() throws Exception {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", 2); item.put("skuId", 3); item.put("quantity", 2);
        Map<String, Object> body = new HashMap<>();
        body.put("addressId", 1); body.put("items", Collections.singletonList(item));
        body.put("paymentMethod", "alipay"); body.put("remark", "隔离测试");
        String resp = mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        xiaoWangOrderId = objectMapper.readTree(resp).get("id").asLong();
    }

    @Test @Order(5) @DisplayName("小李订单为空")
    @WithCustomUser(userId = 2L, username = "consumer2", roles = "USER")
    void t5_otherOrders() throws Exception {
        mockMvc.perform(get("/order/list").param("page","1").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.records").isEmpty());
    }

    @Test @Order(6) @DisplayName("小王订单有记录")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void t6_ownOrders() throws Exception {
        mockMvc.perform(get("/order/list").param("page","1").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.records").isArray())
                .andExpect(jsonPath("$.records").isNotEmpty());
    }

    @Test @Order(7) @DisplayName("小李不能取消小王订单")
    @WithCustomUser(userId = 2L, username = "consumer2", roles = "USER")
    void t7_crossUser() throws Exception {
        Assertions.assertNotNull(xiaoWangOrderId);
        mockMvc.perform(put("/order/" + xiaoWangOrderId + "/cancel"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(8) @DisplayName("收藏隔离")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void t8_fav() throws Exception {
        mockMvc.perform(post("/favorites/1")).andExpect(status().isOk());
    }

    @Test @Order(9) @DisplayName("小李收藏为空")
    @WithCustomUser(userId = 2L, username = "consumer2", roles = "USER")
    void t9_otherFav() throws Exception {
        mockMvc.perform(get("/favorites"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
}