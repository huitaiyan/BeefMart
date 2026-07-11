package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Review;
import com.yuanhaoran.vo.ReviewVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评价Mapper
 */
public interface ReviewMapper extends BaseMapper<Review> {
    
    /**
     * 根据商品ID分页查询评价
     * @param page 分页对象
     * @param productId 商品ID
     * @return 分页结果（Record 为 Review，需在 Service 中转换为 ReviewVO）
     */
    IPage<Review> selectReviewsByProductId(Page<Review> page, @Param("productId") Long productId);
    
    /**
     * 根据订单ID和订单项ID查询评价
     * @param orderId 订单ID
     * @param orderItemId 订单项ID
     * @return 评价信息
     */
    Review selectByOrderAndItem(@Param("orderId") Long orderId, @Param("orderItemId") Long orderItemId);
    
    /**
     * 根据用户ID查询评价列表
     * @param userId 用户ID
     * @return 评价列表
     */
    List<Review> selectByUserId(@Param("userId") Long userId);
}