package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.BrowseHistory;
import com.yuanhaoran.mapper.BrowseHistoryMapper;
import com.yuanhaoran.service.BrowseHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 用户浏览历史服务实现类
 */
@Slf4j
@Service
public class BrowseHistoryServiceImpl extends ServiceImpl<BrowseHistoryMapper, BrowseHistory> implements BrowseHistoryService {

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addBrowseHistory(Long userId, Long productId) {
        try {
            // 检查是否已存在浏览记录
            BrowseHistory existing = browseHistoryMapper.selectByUserIdAndProductId(userId, productId);
            if (existing != null) {
                // 更新浏览时间
                existing.setViewTime(new Date());
                return updateById(existing);
            }

            // 创建浏览历史记录
            BrowseHistory history = new BrowseHistory();
            history.setUserId(userId);
            history.setProductId(productId);
            history.setViewTime(new Date());

            return save(history);
        } catch (Exception e) {
            log.error("添加浏览历史失败: {}, 用户ID: {}, 商品ID: {}", e.getMessage(), userId, productId);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeBrowseHistory(Long userId, Long historyId) {
        try {
            int result = browseHistoryMapper.deleteByUserIdAndId(userId, historyId);
            return result > 0;
        } catch (Exception e) {
            log.error("删除浏览历史失败: {}, 用户ID: {}, 历史ID: {}", e.getMessage(), userId, historyId);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeBrowseHistoryByProductId(Long userId, Long productId) {
        try {
            int result = browseHistoryMapper.deleteByUserIdAndProductId(userId, productId);
            return result > 0;
        } catch (Exception e) {
            log.error("删除浏览历史失败: {}, 用户ID: {}, 商品ID: {}", e.getMessage(), userId, productId);
            return false;
        }
    }

    @Override
    public List<BrowseHistory> getBrowseHistoryByUserId(Long userId) {
        try {
            return browseHistoryMapper.selectByUserId(userId);
        } catch (Exception e) {
            log.error("获取浏览历史失败: {}, 用户ID: {}", e.getMessage(), userId);
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearBrowseHistory(Long userId) {
        try {
            int result = browseHistoryMapper.deleteByUserId(userId);
            return result > 0;
        } catch (Exception e) {
            log.error("清空浏览历史失败: {}, 用户ID: {}", e.getMessage(), userId);
            return false;
        }
    }

}
