package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.OrderCoupon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单优惠券Mapper
 */
public interface OrderCouponMapper extends BaseMapper<OrderCoupon> {

    List<OrderCoupon> selectByOrderId(@Param("orderId") Long orderId);

    int releaseLockedByOrderId(@Param("orderId") Long orderId);

    int consumeLockedByOrderId(@Param("orderId") Long orderId);
}

