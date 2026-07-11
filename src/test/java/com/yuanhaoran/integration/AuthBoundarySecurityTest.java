package com.yuanhaoran.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.config.WithCustomUser;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * S1: 认证与授权边界安全测试
 * 验证 @PreAuthorize 角色隔离有效
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("S1: 认证授权边界安全测试")
class AuthBoundarySecurityTest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    // 普通用户不能操作需要 ADMIN 权限的接口 (Product POST @PreAuthorize("hasRole('ADMIN')"))

    @Test @DisplayName("用户添加商品 -> 403")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void consumerAddProduct_forbidden() throws Exception {
        mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"越权商品\",\"price\":999}"))
                .andExpect(status().is4xxClientError());
    }

    @Test @DisplayName("商家添加商品 -> 403 (仅ADMIN可添加)")
    @WithCustomUser(userId = 4L, username = "merchant", roles = "MERCHANT")
    void merchantAddProduct_forbidden() throws Exception {
        mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"越权商品\",\"price\":999}"))
                .andExpect(status().is4xxClientError());
    }

    // 商家可以查看订单后台 (OrderController /admin/list @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')"))

    @Test @DisplayName("商家查看订单后台 -> 200")
    @WithCustomUser(userId = 4L, username = "merchant", roles = "MERCHANT")
    void merchantViewAdminOrders_ok() throws Exception {
        mockMvc.perform(get("/order/admin/list").param("page", "1").param("size", "5"))
                .andExpect(status().isOk());
    }

    // 商家发货 (ROLE_MERCHANT)

    @Test @DisplayName("普通用户发货 -> 拒绝")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void consumerShip_forbidden() throws Exception {
        mockMvc.perform(put("/order/admin/1/ship")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"logisticsCompany\":\"SF\"}"))
                .andExpect(status().is4xxClientError());
    }

    // 用户更新商品 -> 403

    @Test @DisplayName("用户更新商品 -> 403")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void consumerUpdateProduct_forbidden() throws Exception {
        mockMvc.perform(put("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1,\"name\":\"篡改商品\"}"))
                .andExpect(status().is4xxClientError());
    }

    // 用户删除商品 -> 403

    @Test @DisplayName("用户删除商品 -> 403")
    @WithCustomUser(userId = 1L, username = "consumer", roles = "USER")
    void consumerDeleteProduct_forbidden() throws Exception {
        mockMvc.perform(delete("/product/1"))
                .andExpect(status().is4xxClientError());
    }
}