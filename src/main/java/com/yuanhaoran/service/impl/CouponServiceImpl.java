package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.UserCoupon;
import com.yuanhaoran.mapper.CouponMapper;
import com.yuanhaoran.mapper.UserCouponMapper;
import com.yuanhaoran.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 优惠券服务实现类
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    @Autowired
    private UserCouponMapper userCouponMapper;

    /**
     * 创建优惠券
     * @param coupon 优惠券信息
     * @return 是否创建成功
     */
    @Override
    public boolean createCoupon(Coupon coupon) {
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setReceivedCount(0);
        return save(coupon);
    }

    /**
     * 更新优惠券状态
     * @param id 优惠券ID
     * @param status 状态
     * @return 是否更新成功
     */
    @Override
    public boolean updateCouponStatus(Long id, Integer status) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setStatus(status);
        return updateById(coupon);
    }

    /**
     * 获取可用优惠券列表
     * @return 优惠券列表
     */
    @Override
    public List<Coupon> getAvailableCoupons() {
        return ((CouponMapper) baseMapper).selectAvailable();
    }

    /**
     * 用户领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否领取成功
     */
    @Override
    @Transactional
    public boolean receiveCoupon(Long userId, Long couponId) {
        // 查询优惠券信息
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        // 检查优惠券是否可用（启用、在活动时间内、且库存充足）
        if (coupon.getStatus() != 1) {
            return false;
        }
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            return false;
        }
        if (coupon.getReceivedCount() != null && coupon.getTotalCount() != null && coupon.getReceivedCount() >= coupon.getTotalCount()) {
            return false;
        }

        // 一种优惠券只能领取一次
        if (userCouponMapper.countByUserIdAndCouponId(userId, couponId) > 0) {
            return false;
        }

        // 计算用户券过期时间：min(领取时间+validDays, 模板endTime)
        LocalDateTime expireTime = coupon.getEndTime();
        if (coupon.getValidDays() != null && coupon.getValidDays() > 0) {
            LocalDateTime byDays = now.plus(coupon.getValidDays(), ChronoUnit.DAYS);
            if (byDays.isBefore(expireTime)) {
                expireTime = byDays;
            }
        }

        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setCouponName(coupon.getName());
        userCoupon.setType(coupon.getType());
        userCoupon.setAmount(coupon.getAmount());
        userCoupon.setDiscount(coupon.getDiscount());
        userCoupon.setMinSpend(coupon.getMinSpend());
        userCoupon.setStartTime(coupon.getStartTime());
        userCoupon.setEndTime(coupon.getEndTime());
        userCoupon.setExpireTime(expireTime);
        userCoupon.setScopeType(coupon.getScopeType());
        userCoupon.setProductId(coupon.getProductId());
        userCoupon.setStatus(0); // 初始状态为未使用
        userCoupon.setReceiveTime(now);

        // 保存用户优惠券
        if (userCouponMapper.insert(userCoupon) <= 0) {
            return false;
        }

        // 更新优惠券已领取数量
        if (coupon.getReceivedCount() == null) {
            coupon.setReceivedCount(0);
        }
        coupon.setReceivedCount(coupon.getReceivedCount() + 1);
        return updateById(coupon);
    }

    /**
     * 用户使用优惠券
     * @param userCouponId 用户优惠券ID
     * @return 是否使用成功
     */
    @Override
    public boolean useCoupon(Long userCouponId) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || userCoupon.getStatus() != 0) {
            return false;
        }

        // 检查优惠券是否过期
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(userCoupon.getExpireTime())) {
            userCoupon.setStatus(2);
            userCouponMapper.updateById(userCoupon);
            return false;
        }
        // 检查是否在可用时间窗口内
        if (now.isBefore(userCoupon.getStartTime()) || now.isAfter(userCoupon.getEndTime())) {
            return false;
        }

        userCoupon.setStatus(1); // 标记为已使用
        userCoupon.setUseTime(now);
        return userCouponMapper.updateById(userCoupon) > 0;
    }

    /**
     * 根据用户ID获取优惠券列表
     * @param userId 用户ID
     * @return 优惠券列表
     */
    @Override
    public List<UserCoupon> getUserCoupons(Long userId) {
        // 查询前先将过期券标记为已过期
        userCouponMapper.markExpired(userId, LocalDateTime.now());
        return userCouponMapper.selectByUserId(userId);
    }

    /**
     * 根据用户ID和状态获取优惠券列表
     * @param userId 用户ID
     * @param status 状态
     * @return 优惠券列表
     */
    @Override
    public List<UserCoupon> getUserCouponsByStatus(Long userId, Integer status) {
        // 查询前先将过期券标记为已过期
        userCouponMapper.markExpired(userId, LocalDateTime.now());
        return userCouponMapper.selectByUserIdAndStatus(userId, status);
    }

}
