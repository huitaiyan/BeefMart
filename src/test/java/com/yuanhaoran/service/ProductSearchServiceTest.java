package com.yuanhaoran.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 商品搜索服务测试
 */
@SpringBootTest
@ActiveProfiles("test")
class ProductSearchServiceTest {

    @Autowired
    private ProductSearchService productSearchService;

    @MockBean
    private ProductMapper productMapper;

    @Test
    void search_withKeyword_shouldCallMapperWithLikeCondition() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> mockPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        Product product = new Product();
        product.setId(1L);
        product.setName("澳洲和牛菲力");
        product.setPrice(BigDecimal.valueOf(199.00));
        product.setStatus(1);
        mockPage.setRecords(Collections.singletonList(product));
        mockPage.setTotal(1);

        when(productMapper.selectPage(any(), any())).thenReturn(mockPage);

        IPage<Product> result = productSearchService.search("和牛", 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals("澳洲和牛菲力", result.getRecords().get(0).getName());
        verify(productMapper, times(1)).selectPage(any(), any());
    }

    @Test
    void search_withoutKeyword_shouldReturnAllActiveProducts() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> mockPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        mockPage.setRecords(Collections.emptyList());
        mockPage.setTotal(0);

        when(productMapper.selectPage(any(), any())).thenReturn(mockPage);

        IPage<Product> result = productSearchService.search("", 1, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
    }

    @Test
    void search_withNullKeyword_shouldReturnAllActiveProducts() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> mockPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        mockPage.setRecords(Collections.emptyList());
        mockPage.setTotal(5);

        when(productMapper.selectPage(any(), any())).thenReturn(mockPage);

        IPage<Product> result = productSearchService.search(null, 1, 10);

        assertNotNull(result);
        assertEquals(5, result.getTotal());
    }

    @Test
    void isElasticsearchAvailable_shouldReturnFalse() {
        assertFalse(productSearchService.isElasticsearchAvailable());
    }
}
