package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.BrowseHistory;

import java.util.List;

/**
 * 用户浏览历史服务接口
 */
public interface BrowseHistoryService extends IService<BrowseHistory> {

    /**
     * 添加浏览历史
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    boolean addBrowseHistory(Long userId, Long productId);

    /**
     * 删除浏览历史
     * @param userId 用户ID
     * @param historyId 浏览历史ID
     * @return 是否删除成功
     */
    boolean removeBrowseHistory(Long userId, Long historyId);

    /**
     * 根据商品ID删除浏览历史
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 是否删除成功
     */
    boolean removeBrowseHistoryByProductId(Long userId, Long productId);

    /**
     * 获取用户浏览历史列表
     * @param userId 用户ID
     * @return 浏览历史列表
     */
    List<BrowseHistory> getBrowseHistoryByUserId(Long userId);

    /**
     * 清空用户浏览历史
     * @param userId 用户ID
     * @return 是否清空成功
     */
    boolean clearBrowseHistory(Long userId);

}
