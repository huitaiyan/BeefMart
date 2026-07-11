package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanhaoran.entity.Review;
import com.yuanhaoran.entity.Order;
import com.yuanhaoran.entity.OrderItem;
import com.yuanhaoran.mapper.ReviewMapper;
import com.yuanhaoran.mapper.OrderMapper;
import com.yuanhaoran.mapper.OrderItemMapper;
import com.yuanhaoran.mapper.ReviewReplyMapper;
import com.yuanhaoran.service.ReviewService;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.dto.ReviewCreateDTO;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.vo.ReviewVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价服务实现类
 */
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private ReviewReplyMapper reviewReplyMapper;

    @Autowired
    private UserService userService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO createReview(Long userId, ReviewCreateDTO reviewCreateDTO) {
        // 验证订单和用户关系
        Order order = orderMapper.selectById(reviewCreateDTO.getOrderId());
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getUserId().equals(userId), "无权评价该订单");
        Assert.isTrue(order.getStatus() == 3, "只有已完成的订单才能评价");
        
        // 验证订单项
        OrderItem orderItem = orderItemMapper.selectById(reviewCreateDTO.getOrderItemId());
        Assert.notNull(orderItem, "订单项不存在");
        Assert.isTrue(orderItem.getOrderId().equals(reviewCreateDTO.getOrderId()), "订单项不属于该订单");
        
        // 检查是否已经评价过
        Review existingReview = reviewMapper.selectByOrderAndItem(reviewCreateDTO.getOrderId(), reviewCreateDTO.getOrderItemId());
        Review review;
        
        if (existingReview != null) {
            // 如果已经评价过，更新评价
            review = existingReview;
            review.setRating(reviewCreateDTO.getRating());
            review.setContent(reviewCreateDTO.getContent());
            review.setIsAnonymous(reviewCreateDTO.getIsAnonymous());
            review.setUpdateTime(new Date());
        } else {
            // 如果没有评价过，创建新评价
            review = new Review();
            review.setProductId(reviewCreateDTO.getProductId());
            review.setUserId(userId);
            review.setOrderId(reviewCreateDTO.getOrderId());
            review.setOrderItemId(reviewCreateDTO.getOrderItemId());
            review.setRating(reviewCreateDTO.getRating());
            review.setContent(reviewCreateDTO.getContent());
            review.setIsAnonymous(reviewCreateDTO.getIsAnonymous());
            review.setCreateTime(new Date());
            review.setUpdateTime(new Date());
        }
        
        // 处理图片URLs
        if (reviewCreateDTO.getImageUrls() != null && !reviewCreateDTO.getImageUrls().isEmpty()) {
            String imageUrlsStr = String.join(",", reviewCreateDTO.getImageUrls());
            review.setImageUrls(imageUrlsStr);
        } else {
            // 如果没有图片，清空图片URLs
            review.setImageUrls(null);
        }
        
        // 保存评价
        saveOrUpdate(review);

        // 评价保存后，按“该订单下评价条数”判断是否全部已评价，避免并行提交时漏更新
        List<OrderItem> items = orderItemMapper.selectByOrderId(reviewCreateDTO.getOrderId());
        long reviewCount = reviewMapper.selectCount(
                new QueryWrapper<Review>().eq("order_id", reviewCreateDTO.getOrderId()));
        if (items != null && !items.isEmpty() && reviewCount >= items.size()) {
            // 仅更新 status、update_time，且仅当当前为待评价(3)时改为已完成(4)，避免覆盖其他状态
            orderMapper.update(null, new UpdateWrapper<Order>()
                    .eq("id", reviewCreateDTO.getOrderId())
                    .eq("status", 3)
                    .set("status", 4)
                    .set("update_time", new Date()));
        }

        // 转换为VO
        return convertToReviewVO(review);
    }
    
    @Override
    public IPage<ReviewVO> getReviewsByProductId(Page<Review> page, Long productId) {
        IPage<Review> rawPage = reviewMapper.selectReviewsByProductId(page, productId);
        Page<ReviewVO> voPage = new Page<>(rawPage.getCurrent(), rawPage.getSize(), rawPage.getTotal());
        List<ReviewVO> list = rawPage.getRecords().stream().map(this::convertToReviewVO).collect(Collectors.toList());
        voPage.setRecords(list);
        return voPage;
    }
    
    @Override
    public boolean canReview(Long userId, Long orderId, Long orderItemId) {
        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }
        
        // 验证订单是否属于该用户
        if (!order.getUserId().equals(userId)) {
            return false;
        }
        
        // 验证订单状态是否为已完成
        if (order.getStatus() != 3) {
            return false;
        }
        
        // 查询订单项
        OrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null || !orderItem.getOrderId().equals(orderId)) {
            return false;
        }
        
        // 检查是否已经评价过
        Review existingReview = reviewMapper.selectByOrderAndItem(orderId, orderItemId);
        return existingReview == null;
    }
    
    @Override
    public Review getReviewByOrderAndItem(Long orderId, Long orderItemId) {
        return reviewMapper.selectByOrderAndItem(orderId, orderItemId);
    }
    
    @Override
    public List<ReviewVO> getReviewsByUserId(Long userId) {
        // 查询用户的评价列表
        List<Review> reviews = reviewMapper.selectByUserId(userId);
        
        // 转换为VO列表
        return reviews.stream().map(this::convertToReviewVO).collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteReview(Long userId, Long reviewId) {
        // 查询评价
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            return false;
        }
        
        // 验证评价是否属于该用户
        if (!review.getUserId().equals(userId)) {
            return false;
        }
        
        // 删除评价
        return removeById(reviewId);
    }
    
    /**
     * 将Review转换为ReviewVO
     * @param review 评价实体
     * @return 评价VO
     */
    private ReviewVO convertToReviewVO(Review review) {
        ReviewVO reviewVO = new ReviewVO();
        BeanUtils.copyProperties(review, reviewVO);
        if (Boolean.TRUE.equals(review.getIsAnonymous())) {
            reviewVO.setUsername("匿名用户");
        } else {
            User u = userService.getById(review.getUserId());
            if (u != null) reviewVO.setUsername(u.getUsername());
        }
        if (review.getImageUrls() != null && !review.getImageUrls().isEmpty()) {
            reviewVO.setImageUrls(java.util.Arrays.asList(review.getImageUrls().split(",")));
        }
        
        // 填充商品相关信息
        OrderItem orderItem = orderItemMapper.selectById(review.getOrderItemId());
        if (orderItem != null) {
            reviewVO.setProductName(orderItem.getProductName());
            reviewVO.setProductImage(orderItem.getImage());
            reviewVO.setProductSpec(orderItem.getSkuName());
        }
        
        // 暂时不处理评价回复，因为ReviewReplyMapper.xml文件不存在
        reviewVO.setReplies(null);
        return reviewVO;
    }
}