package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.CartItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车商品Mapper
 */
public interface CartItemMapper extends BaseMapper<CartItem> {

    /**
     * 根据用户ID获取购物车商品列表
     * @param userId 用户ID
     * @return 购物车商品列表
     */
    List<CartItem> selectByUserId(Long userId);

    /**
     * 根据用户ID和商品ID获取购物车商品
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 购物车商品
     */
    CartItem selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 根据用户ID获取购物车商品数量
     * @param userId 用户ID
     * @return 购物车商品数量
     */
    Integer selectCountByUserId(Long userId);

    /**
     * 根据用户ID删除购物车商品
     * @param userId 用户ID
     * @return 删除数量
     */
    Integer deleteByUserId(Long userId);

}
