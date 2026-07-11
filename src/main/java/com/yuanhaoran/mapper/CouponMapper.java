package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.Coupon;

import java.util.List;

/**
 * 优惠券Mapper
 */
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 获取可用优惠券列表
     * @return 优惠券列表
     */
    List<Coupon> selectAvailable();

}
