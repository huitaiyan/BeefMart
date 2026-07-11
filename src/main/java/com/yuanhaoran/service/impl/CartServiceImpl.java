package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.CartItem;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.mapper.CartItemMapper;
import com.yuanhaoran.service.CartService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.vo.CartItemVO;
import com.yuanhaoran.vo.ProductSkuVO;
import com.yuanhaoran.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 */
@Slf4j
@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private ProductService productService;

    @Override
    public List<CartItem> getCartList(Long userId) {
        Assert.notNull(userId, "用户ID不能为空");
        return cartItemMapper.selectByUserId(userId);
    }

    @Override
    public List<CartItemVO> getCartListWithStock(Long userId) {
        Assert.notNull(userId, "用户ID不能为空");
        // 获取购物车商品列表
        List<CartItem> cartItems = cartItemMapper.selectByUserId(userId);
        // 转换为包含库存信息的CartItemVO列表
        return cartItems.stream().map(item -> {
            CartItemVO vo = new CartItemVO();
            // 复制基本信息
            BeanUtils.copyProperties(item, vo);
            // 查询商品信息
            Product product = productService.getById(item.getProductId());
            
            int availableStock = 0;
            BigDecimal price = BigDecimal.ZERO;
            
            if (product != null) {
                // 设置商品名称、图片
                vo.setProductName(product.getName());
                vo.setImage(product.getImage());
                
                // 获取商品详情，包含规格信息
                ProductVO productVO = productService.getProductDetail(item.getProductId());
                
                if (productVO != null && productVO.getSkus() != null && !productVO.getSkus().isEmpty()) {
                    // 根据规格ID获取对应规格
                    com.yuanhaoran.vo.ProductSkuVO skuVO = productVO.getSkus().stream()
                            .filter(sku -> sku.getId().equals(item.getProductSkuId()))
                            .findFirst()
                            .orElse(null);
                    
                    if (skuVO != null) {
                        // 使用规格价格和库存
                        price = skuVO.getPrice();
                        availableStock = skuVO.getStock();
                    } else {
                        // 没有找到对应的规格，使用商品默认价格和库存
                        price = product.getPrice();
                        availableStock = product.getStock();
                    }
                } else {
                    // 商品没有规格，使用商品默认价格和库存
                    price = product.getPrice();
                    availableStock = product.getStock();
                }
            }
            
            // 设置价格和库存
            vo.setPrice(price);
            vo.setStock(availableStock);
            
            // 购物车数量不超过实时商品库存，避免超卖；若 DB 中数量大于库存，回写修正以保证与数据库一致
            int capped = Math.min(item.getQuantity(), availableStock);
            vo.setQuantity(capped);
            if (item.getQuantity() > availableStock) {
                item.setQuantity(capped);
                item.setUpdateTime(new Date());
                updateById(item);
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addToCart(Long userId, Long productId, Long skuId, Integer quantity) {
        Assert.notNull(userId, "用户ID不能为空");
        Assert.notNull(productId, "商品ID不能为空");
        Assert.notNull(quantity, "商品数量不能为空");
        Assert.isTrue(quantity > 0, "商品数量必须大于0");

        try {
            // 检查商品是否存在
            Product product = productService.getById(productId);
            Assert.notNull(product, "商品不存在");
            
            // 获取商品规格信息
            ProductVO productVO = productService.getProductDetail(productId);
            Assert.notNull(productVO, "商品详情不存在");
            
            // 根据skuId获取对应的规格
            ProductSkuVO selectedSku = null;
            if (skuId != null && productVO.getSkus() != null) {
                selectedSku = productVO.getSkus().stream()
                        .filter(sku -> sku.getId().equals(skuId))
                        .findFirst()
                        .orElse(null);
            }
            
            // 检查库存
            int availableStock = product.getStock();
            if (selectedSku != null) {
                availableStock = selectedSku.getStock();
            }
            Assert.isTrue(quantity <= availableStock, "商品库存不足");

            // 检查购物车中是否已存在该商品和规格
            CartItem existingItem = cartItemMapper.selectByUserIdAndProductId(userId, productId);
            boolean isSameSku = existingItem != null && ((skuId == null && existingItem.getProductSkuId() == null) || 
                                                    (skuId != null && skuId.equals(existingItem.getProductSkuId())));

            if (existingItem != null && isSameSku) {
                // 如果已存在相同商品和规格，则更新数量
                int newQuantity = existingItem.getQuantity() + quantity;
                Assert.isTrue(newQuantity <= availableStock, "商品库存不足");
                existingItem.setQuantity(newQuantity);
                existingItem.setUpdateTime(new Date());
                return updateById(existingItem);
            } else {
                // 如果不存在，则添加新商品
                CartItem cartItem = new CartItem();
                cartItem.setUserId(userId);
                cartItem.setProductId(productId);
                cartItem.setProductSkuId(skuId);
                cartItem.setProductName(product.getName());
                cartItem.setImage(product.getImage());
                // 使用规格价格或商品价格
                cartItem.setPrice(selectedSku != null ? selectedSku.getPrice() : product.getPrice());
                cartItem.setQuantity(quantity);
                
                cartItem.setCreateTime(new Date());
                cartItem.setUpdateTime(new Date());
                return save(cartItem);
            }
        } catch (Exception e) {
            log.error("添加商品到购物车失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        Assert.notNull(userId, "用户ID不能为空");
        Assert.notNull(cartItemId, "购物车商品ID不能为空");
        Assert.notNull(quantity, "商品数量不能为空");
        Assert.isTrue(quantity > 0, "商品数量必须大于0");

        try {
            // 获取购物车商品
            CartItem cartItem = getById(cartItemId);
            Assert.notNull(cartItem, "购物车商品不存在");

            // 检查是否是当前用户的购物车商品
            Assert.isTrue(cartItem.getUserId().equals(userId), "无权操作其他用户的购物车商品");

            // 查询商品信息
            Product product = productService.getById(cartItem.getProductId());
            Assert.notNull(product, "商品不存在");
            
            // 检查商品总库存
            Assert.isTrue(quantity <= product.getStock(), "商品库存不足");

            // 更新购物车商品数量
            cartItem.setQuantity(quantity);
            cartItem.setUpdateTime(new Date());
            return updateById(cartItem);
        } catch (Exception e) {
            log.error("更新购物车商品失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCartItem(Long userId, Long cartItemId) {
        Assert.notNull(userId, "用户ID不能为空");
        Assert.notNull(cartItemId, "购物车商品ID不能为空");

        try {
            // 获取购物车商品
            CartItem cartItem = getById(cartItemId);
            Assert.notNull(cartItem, "购物车商品不存在");

            // 检查是否是当前用户的购物车商品
            Assert.isTrue(cartItem.getUserId().equals(userId), "无权操作其他用户的购物车商品");

            // 删除购物车商品
            return removeById(cartItemId);
        } catch (Exception e) {
            log.error("删除购物车商品失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCart(Long userId) {
        Assert.notNull(userId, "用户ID不能为空");

        try {
            // 删除用户的所有购物车商品
            int deleteCount = cartItemMapper.deleteByUserId(userId);
            return deleteCount >= 0;
        } catch (Exception e) {
            log.error("清空购物车失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Integer getCartCount(Long userId) {
        Assert.notNull(userId, "用户ID不能为空");

        try {
            // 获取用户的购物车商品数量
            return cartItemMapper.selectCountByUserId(userId);
        } catch (Exception e) {
            log.error("获取购物车商品数量失败: {}", e.getMessage(), e);
            return 0;
        }
    }

}
