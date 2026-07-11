package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.UserCoupon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户优惠券Mapper
 */
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    /**
     * 根据用户ID获取优惠券列表
     * @param userId 用户ID
     * @return 优惠券列表
     */
    List<UserCoupon> selectByUserId(Long userId);

    /**
     * 根据用户ID和状态获取优惠券列表
     * @param userId 用户ID
     * @param status 状态
     * @return 优惠券列表
     */
    List<UserCoupon> selectByUserIdAndStatus(Long userId, Integer status);

    /**
     * 统计用户是否已领取过某张优惠券（用于“一券只能领取一次”）
     */
    int countByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);

    /**
     * 查询用户未使用的某张优惠券（模板ID）
     */
    UserCoupon selectUnusedByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);

    /**
     * 查询用户已被该订单锁定的优惠券（模板ID）
     */
    UserCoupon selectLockedByUserIdAndCouponIdAndOrderId(
            @Param("userId") Long userId,
            @Param("couponId") Long couponId,
            @Param("orderId") Long orderId
    );

    /**
     * 将已过期的未使用优惠券标记为过期
     */
    int markExpired(@Param("userId") Long userId, @Param("now") java.time.LocalDateTime now);

    /**
     * 下单锁券：把未使用券置为锁定并绑定订单
     */
    int lockByUserIdAndCouponId(
            @Param("userId") Long userId,
            @Param("couponId") Long couponId,
            @Param("orderId") Long orderId,
            @Param("now") java.time.LocalDateTime now
    );

    /**
     * 取消/关闭支付释放锁：若已过期则置为过期，否则恢复未使用
     */
    int unlockByOrder(
            @Param("userId") Long userId,
            @Param("couponId") Long couponId,
            @Param("orderId") Long orderId,
            @Param("now") java.time.LocalDateTime now
    );

    /**
     * 支付成功核销锁定券
     */
    int consumeLockedByOrder(
            @Param("userId") Long userId,
            @Param("couponId") Long couponId,
            @Param("orderId") Long orderId,
            @Param("useTime") java.time.LocalDateTime useTime
    );

    /**
     * 支付成功：核销该订单锁定的所有用户券
     */
    int consumeLockedByOrderAll(
            @Param("userId") Long userId,
            @Param("orderId") Long orderId,
            @Param("useTime") java.time.LocalDateTime useTime
    );

    /**
     * 取消/关闭支付：释放该订单锁定的所有用户券
     */
    int unlockByOrderAll(
            @Param("userId") Long userId,
            @Param("orderId") Long orderId,
            @Param("now") java.time.LocalDateTime now
    );

    /**
     * 核销优惠券（置为已使用并绑定订单）
     */
    int consumeByUserIdAndCouponId(
            @Param("userId") Long userId,
            @Param("couponId") Long couponId,
            @Param("useTime") java.time.LocalDateTime useTime,
            @Param("orderId") Long orderId
    );

}
