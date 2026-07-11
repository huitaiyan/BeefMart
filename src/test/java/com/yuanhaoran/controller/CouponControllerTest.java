package com.yuanhaoran.controller;

import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.UserCoupon;
import com.yuanhaoran.service.CouponService;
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
 * 优惠券 API 自动化测试
 */
class CouponControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CouponService couponService;

    @Test
    void getAvailableCoupons_shouldReturnList() throws Exception {
        when(couponService.getAvailableCoupons()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/coupons/available").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void receiveCoupon_shouldReturnOk() throws Exception {
        when(couponService.receiveCoupon(1L, 1L)).thenReturn(true);

        mockMvc.perform(post("/coupons/receive").param("couponId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getUserCoupons_shouldReturnList() throws Exception {
        when(couponService.getUserCoupons(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/coupons/user").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
