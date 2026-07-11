package com.yuanhaoran.controller;

import com.yuanhaoran.service.ReviewService;
import com.yuanhaoran.vo.ReviewVO;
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
 * 评价 API 自动化测试
 */
class ReviewControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void createReview_shouldReturnReviewVO() throws Exception {
        ReviewVO vo = new ReviewVO();
        vo.setId(1L);
        vo.setProductId(1L);
        vo.setRating(5);
        vo.setContent("很好");
        when(reviewService.createReview(eq(1L), any())).thenReturn(vo);

        String body = "{\"productId\":1,\"orderId\":1,\"orderItemId\":1,\"rating\":5,\"content\":\"很好\"}";
        mockMvc.perform(post("/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.content").value("很好"));
    }

    @Test
    void getReviewsByProductId_shouldReturnPage() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ReviewVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(reviewService.getReviewsByProductId(any(), eq(1L))).thenReturn(page);

        mockMvc.perform(get("/review/product/1").param("page", "1").param("size", "10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getReviewsByUser_shouldReturnList() throws Exception {
        when(reviewService.getReviewsByUserId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/review/user").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
