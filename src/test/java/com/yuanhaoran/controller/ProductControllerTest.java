package com.yuanhaoran.controller;

import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.vo.ProductVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品 API 自动化测试
 */
class ProductControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void getProductDetail_shouldReturnProductVO() throws Exception {
        ProductVO vo = new ProductVO();
        vo.setId(1L);
        vo.setName("澳洲和牛菲力");
        vo.setPrice(BigDecimal.valueOf(199.00));
        vo.setStatus(1);
        when(productService.getProductDetail(1L)).thenReturn(vo);

        mockMvc.perform(get("/product/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("澳洲和牛菲力"))
                .andExpect(jsonPath("$.price").value(199.00));
    }

    @Test
    void getProductPage_shouldReturnPage() throws Exception {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ProductVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        when(productService.getProductPage(any(), eq(null), eq(null), eq(null), eq(null), eq(null), eq(null), eq(false)))
                .thenReturn(page);

        mockMvc.perform(get("/product/page")
                        .param("page", "1")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void searchProducts_shouldReturnList() throws Exception {
        when(productService.searchProducts("菲力")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/product/search").param("keyword", "菲力").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getHotProducts_shouldReturnList() throws Exception {
        when(productService.getHotProducts(5)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/product/hot").param("limit", "5").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void getProductsByIds_shouldReturnList() throws Exception {
        when(productService.getProductsByIds(anyList())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/product/by-ids").param("ids", "1,2,3").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void test_shouldReturnHello() throws Exception {
        mockMvc.perform(get("/product/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Product!"));
    }
}
