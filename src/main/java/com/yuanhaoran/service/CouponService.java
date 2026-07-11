package com.yuanhaoran.service;

import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.UserCoupon;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService extends IService<Coupon> {

    /**
     * 创建优惠券
     * @param coupon 优惠券信息
     * @return 是否创建成功
     */
    boolean createCoupon(Coupon coupon);

    /**
     * 更新优惠券状态
     * @param id 优惠券ID
     * @param status 状态
     * @return 是否更新成功
     */
    boolean updateCouponStatus(Long id, Integer status);

    /**
     * 获取可用优惠券列表
     * @return 优惠券列表
     */
    List<Coupon> getAvailableCoupons();

    /**
     * 用户领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否领取成功
     */
    boolean receiveCoupon(Long userId, Long couponId);

    /**
     * 用户使用优惠券
     * @param userCouponId 用户优惠券ID
     * @return 是否使用成功
     */
    boolean useCoupon(Long userCouponId);

    /**
     * 根据用户ID获取优惠券列表
     * @param userId 用户ID
     * @return 优惠券列表
     */
    List<UserCoupon> getUserCoupons(Long userId);

    /**
     * 根据用户ID和状态获取优惠券列表
     * @param userId 用户ID
     * @param status 状态
     * @return 优惠券列表
     */
    List<UserCoupon> getUserCouponsByStatus(Long userId, Integer status);

}
