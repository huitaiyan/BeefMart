package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户浏览历史数据访问层
 */
@Mapper
public interface BrowseHistoryMapper extends BaseMapper<BrowseHistory> {

    /**
     * 根据用户ID查询浏览历史列表
     * @param userId 用户ID
     * @return 浏览历史列表
     */
    List<BrowseHistory> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID和商品ID查询浏览历史
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 浏览历史信息
     */
    BrowseHistory selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 根据用户ID和商品ID删除浏览历史
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 删除结果
     */
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 根据用户ID清空浏览历史
     * @param userId 用户ID
     * @return 删除结果
     */
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID和浏览历史ID删除浏览历史
     * @param userId 用户ID
     * @param historyId 浏览历史ID
     * @return 删除结果
     */
    int deleteByUserIdAndId(@Param("userId") Long userId, @Param("historyId") Long historyId);

}
