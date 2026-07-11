package com.yuanhaoran.controller;

import com.yuanhaoran.service.FavoriteService;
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
 * 收藏 API 自动化测试
 */
class FavoriteControllerTest extends ControllerTestBase {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FavoriteService favoriteService;

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void addFavorite_shouldReturnOk() throws Exception {
        when(favoriteService.addFavorite(1L, 1L)).thenReturn(true);

        mockMvc.perform(post("/favorites/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void removeFavorite_shouldReturnOk() throws Exception {
        when(favoriteService.removeFavorite(1L, 1L)).thenReturn(true);

        mockMvc.perform(delete("/favorites/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void getFavorites_shouldReturnList() throws Exception {
        when(favoriteService.getFavoritesByUserId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/favorites").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomUser(userId = 1L, username = "testuser", roles = "USER")
    void checkFavorite_shouldReturnBoolean() throws Exception {
        when(favoriteService.isFavorited(1L, 1L)).thenReturn(true);

        mockMvc.perform(get("/favorites/check/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
