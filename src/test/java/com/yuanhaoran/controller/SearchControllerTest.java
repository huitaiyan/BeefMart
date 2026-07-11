package com.yuanhaoran.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.config.ControllerTestBase;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.service.ProductSearchService;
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
 * 搜索控制器测试
 */
class SearchControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductSearchService productSearchService;

    @Test
    void searchProduct_withKeyword_shouldReturnResults() throws Exception {
        Page<Product> page = new Page<>(1, 20);
        Product product = new Product();
        product.setId(1L);
        product.setName("澳洲和牛菲力");
        product.setPrice(BigDecimal.valueOf(199.00));
        product.setStatus(1);
        page.setRecords(Collections.singletonList(product));
        page.setTotal(1);

        when(productSearchService.search(eq("和牛"), eq(1), eq(20))).thenReturn(page);

        mockMvc.perform(get("/search/product")
                        .param("keyword", "和牛")
                        .param("page", "1")
                        .param("size", "20")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].name").value("澳洲和牛菲力"));
    }

    @Test
    void searchProduct_withoutKeyword_shouldReturnAll() throws Exception {
        Page<Product> page = new Page<>(1, 20);
        page.setRecords(Collections.emptyList());
        page.setTotal(0);

        when(productSearchService.search(eq(""), eq(1), eq(20))).thenReturn(page);

        mockMvc.perform(get("/search/product")
                        .param("page", "1")
                        .param("size", "20")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void engineStatus_shouldReturnEngineInfo() throws Exception {
        when(productSearchService.isElasticsearchAvailable()).thenReturn(false);

        mockMvc.perform(get("/search/engine/status")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engine").value("database"))
                .andExpect(jsonPath("$.esAvailable").value(false));
    }

    @Test
    void engineStatus_whenEsAvailable_shouldReturnElasticsearch() throws Exception {
        when(productSearchService.isElasticsearchAvailable()).thenReturn(true);

        mockMvc.perform(get("/search/engine/status")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engine").value("elasticsearch"))
                .andExpect(jsonPath("$.esAvailable").value(true));
    }
}
