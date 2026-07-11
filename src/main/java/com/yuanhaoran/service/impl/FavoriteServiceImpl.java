package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.Favorite;
import com.yuanhaoran.mapper.FavoriteMapper;
import com.yuanhaoran.service.FavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户收藏服务实现类
 */
@Slf4j
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addFavorite(Long userId, Long productId) {
        try {
            // 检查是否已收藏
            Favorite existing = favoriteMapper.selectByUserIdAndProductId(userId, productId);
            if (existing != null) {
                log.info("商品 {} 已被用户 {} 收藏", productId, userId);
                return false;
            }

            // 创建收藏记录
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setProductId(productId);

            return save(favorite);
        } catch (Exception e) {
            log.error("添加收藏失败: {}, 用户ID: {}, 商品ID: {}", e.getMessage(), userId, productId);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFavorite(Long userId, Long productId) {
        try {
            int result = favoriteMapper.deleteByUserIdAndProductId(userId, productId);
            return result > 0;
        } catch (Exception e) {
            log.error("删除收藏失败: {}, 用户ID: {}, 商品ID: {}", e.getMessage(), userId, productId);
            return false;
        }
    }

    @Override
    public List<Favorite> getFavoritesByUserId(Long userId) {
        try {
            return favoriteMapper.selectByUserId(userId);
        } catch (Exception e) {
            log.error("获取收藏列表失败: {}, 用户ID: {}", e.getMessage(), userId);
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearFavorites(Long userId) {
        try {
            int result = favoriteMapper.deleteByUserId(userId);
            return result > 0;
        } catch (Exception e) {
            log.error("清空收藏失败: {}, 用户ID: {}", e.getMessage(), userId);
            return false;
        }
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        try {
            Favorite existing = favoriteMapper.selectByUserIdAndProductId(userId, productId);
            return existing != null;
        } catch (Exception e) {
            log.error("检查收藏状态失败: {}, 用户ID: {}, 商品ID: {}", e.getMessage(), userId, productId);
            return false;
        }
    }

}
