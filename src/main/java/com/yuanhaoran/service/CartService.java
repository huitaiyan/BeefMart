package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.CartItem;
import com.yuanhaoran.vo.CartItemVO;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService extends IService<CartItem> {

    /**
     * 获取用户购物车商品列表
     * @param userId 用户ID
     * @return 购物车商品列表
     */
    List<CartItem> getCartList(Long userId);

    /**
     * 获取用户购物车商品列表，包含库存信息
     * @param userId 用户ID
     * @return 购物车商品列表，包含库存信息
     */
    List<CartItemVO> getCartListWithStock(Long userId);

    /**
     * 添加商品到购物车
     * @param userId 用户ID
     * @param productId 商品ID
     * @param skuId 商品规格ID
     * @param quantity 商品数量
     * @return 添加结果
     */
    boolean addToCart(Long userId, Long productId, Long skuId, Integer quantity);

    /**
     * 更新购物车商品数量
     * @param userId 用户ID
     * @param cartItemId 购物车商品ID
     * @param quantity 商品数量
     * @return 更新结果
     */
    boolean updateCartItem(Long userId, Long cartItemId, Integer quantity);

    /**
     * 删除购物车商品
     * @param userId 用户ID
     * @param cartItemId 购物车商品ID
     * @return 删除结果
     */
    boolean deleteCartItem(Long userId, Long cartItemId);

    /**
     * 清空购物车
     * @param userId 用户ID
     * @return 清空结果
     */
    boolean clearCart(Long userId);

    /**
     * 获取购物车商品数量
     * @param userId 用户ID
     * @return 购物车商品数量
     */
    Integer getCartCount(Long userId);

}
