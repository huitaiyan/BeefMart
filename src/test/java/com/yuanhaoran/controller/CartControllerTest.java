package com.yuanhaoran.controller;

import com.yuanhaoran.service.CartService;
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
 * 购物车 API 自动化测试
 */
class CartControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getCartList_shouldReturnList() throws Exception {
        when(cartService.getCartListWithStock(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/cart/list").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void addToCart_shouldReturnOk() throws Exception {
        when(cartService.addToCart(eq(1L), eq(1L), any(), eq(2))).thenReturn(true);

        mockMvc.perform(post("/cart/add")
                        .param("productId", "1")
                        .param("quantity", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string("添加成功"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void updateCartItem_shouldReturnOk() throws Exception {
        when(cartService.updateCartItem(1L, 1L, 3)).thenReturn(true);

        mockMvc.perform(put("/cart/update")
                        .param("cartItemId", "1")
                        .param("quantity", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string("更新成功"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void deleteCartItem_shouldReturnOk() throws Exception {
        when(cartService.deleteCartItem(1L, 1L)).thenReturn(true);

        mockMvc.perform(delete("/cart/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("删除成功"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getCartCount_shouldReturnNumber() throws Exception {
        when(cartService.getCartCount(1L)).thenReturn(5);

        mockMvc.perform(get("/cart/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }
}
