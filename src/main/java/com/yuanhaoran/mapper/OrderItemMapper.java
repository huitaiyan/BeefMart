package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单商品Mapper接口
 */
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    /**
     * 根据订单ID查询订单商品
     */
    List<OrderItem> selectByOrderId(Long orderId);

    /**
     * 批量插入订单商品
     */
    int batchInsert(List<OrderItem> orderItems);

    /**
     * 协同过滤：查询购买了指定商品的订单中，还买了哪些其他商品（按共现次数排序）
     * @param productIds 用户已购买的商品ID列表
     * @param limit     返回数量
     */
    List<Long> selectCoPurchasedProducts(@Param("productIds") List<Long> productIds, @Param("limit") Integer limit);
}