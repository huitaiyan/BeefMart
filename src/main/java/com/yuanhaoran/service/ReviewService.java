package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanhaoran.entity.Review;
import com.yuanhaoran.dto.ReviewCreateDTO;
import com.yuanhaoran.vo.ReviewVO;
import java.util.List;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {
    
    /**
     * 创建评价
     * @param userId 用户ID
     * @param reviewCreateDTO 评价创建信息
     * @return 评价信息
     */
    ReviewVO createReview(Long userId, ReviewCreateDTO reviewCreateDTO);
    
    /**
     * 根据商品ID分页查询评价
     * @param page 分页对象
     * @param productId 商品ID
     * @return 分页结果
     */
    IPage<ReviewVO> getReviewsByProductId(Page<Review> page, Long productId);
    
    /**
     * 检查用户是否可以评价该订单商品
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param orderItemId 订单项ID
     * @return 是否可以评价
     */
    boolean canReview(Long userId, Long orderId, Long orderItemId);
    
    /**
     * 根据订单ID和订单项ID查询评价
     * @param orderId 订单ID
     * @param orderItemId 订单项ID
     * @return 评价信息
     */
    Review getReviewByOrderAndItem(Long orderId, Long orderItemId);
    
    /**
     * 根据用户ID获取评价列表
     * @param userId 用户ID
     * @return 评价列表
     */
    List<ReviewVO> getReviewsByUserId(Long userId);
    
    /**
     * 删除评价
     * @param userId 用户ID
     * @param reviewId 评价ID
     * @return 是否删除成功
     */
    boolean deleteReview(Long userId, Long reviewId);
}