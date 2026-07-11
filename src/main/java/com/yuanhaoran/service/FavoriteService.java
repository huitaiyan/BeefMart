package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.Favorite;

import java.util.List;

/**
 * 用户收藏服务接口
 */
public interface FavoriteService extends IService<Favorite> {

    /**
     * 添加收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    boolean addFavorite(Long userId, Long productId);

    /**
     * 删除收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 是否删除成功
     */
    boolean removeFavorite(Long userId, Long productId);

    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @return 收藏列表
     */
    List<Favorite> getFavoritesByUserId(Long userId);

    /**
     * 清空用户收藏
     * @param userId 用户ID
     * @return 是否清空成功
     */
    boolean clearFavorites(Long userId);

    /**
     * 检查商品是否已收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long userId, Long productId);

}
