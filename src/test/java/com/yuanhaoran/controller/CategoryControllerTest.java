package com.yuanhaoran.controller;

import com.yuanhaoran.entity.Category;
import com.yuanhaoran.service.CategoryService;
import com.yuanhaoran.vo.CategoryVO;
import com.yuanhaoran.config.ControllerTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 分类 API 自动化测试
 */
class CategoryControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryService categoryService;

    @Test
    void getCategoryTree_shouldReturnTree() throws Exception {
        List<CategoryVO> tree = Collections.emptyList();
        when(categoryService.getCategoryTree()).thenReturn(tree);

        mockMvc.perform(get("/category/tree").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getFirstLevelCategories_shouldReturnList() throws Exception {
        List<Category> list = Collections.emptyList();
        when(categoryService.getFirstLevelCategories()).thenReturn(list);

        mockMvc.perform(get("/category/first-level").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void getSubCategories_shouldReturnList() throws Exception {
        List<Category> list = Collections.emptyList();
        when(categoryService.getSubCategories(1L)).thenReturn(list);

        mockMvc.perform(get("/category/sub/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
