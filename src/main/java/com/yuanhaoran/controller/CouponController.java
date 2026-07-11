package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.UserCoupon;
import com.yuanhaoran.service.CouponService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupons")
@Tag(name = "优惠券管理")
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 创建优惠券（仅管理员）
     * @param coupon 优惠券信息
     * @return 是否创建成功
     */
    @PostMapping
    @Operation(summary = "创建优惠券")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean createCoupon(@RequestBody Coupon coupon) {
        return couponService.createCoupon(coupon);
    }

    /**
     * 更新优惠券状态（仅管理员）
     * @param id 优惠券ID
     * @param status 状态
     * @return 是否更新成功
     */
    @PutMapping("/status/{id}")
    @Operation(summary = "更新优惠券状态")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean updateCouponStatus(
            @Parameter(name = "id", description = "优惠券ID", required = true) @PathVariable Long id,
            @Parameter(name = "status", description = "状态", required = true) @RequestParam Integer status) {
        return couponService.updateCouponStatus(id, status);
    }

    /**
     * 获取可用优惠券列表
     * @return 优惠券列表
     */
    @GetMapping("/available")
    @Operation(summary = "获取可用优惠券列表")
    public List<Coupon> getAvailableCoupons() {
        return couponService.getAvailableCoupons();
    }

    /**
     * 用户领取优惠券
     * @param couponId 优惠券ID
     * @return 是否领取成功
     */
    @PostMapping("/receive")
    @Operation(summary = "用户领取优惠券")
    public boolean receiveCoupon(
            @Parameter(name = "couponId", description = "优惠券ID", required = true) @RequestParam Long couponId) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return couponService.receiveCoupon(userId, couponId);
    }

    /**
     * 用户使用优惠券
     * @param userCouponId 用户优惠券ID
     * @return 是否使用成功
     */
    @PutMapping("/use/{userCouponId}")
    @Operation(summary = "用户使用优惠券")
    public boolean useCoupon(
            @Parameter(name = "userCouponId", description = "用户优惠券ID", required = true) @PathVariable Long userCouponId) {
        return couponService.useCoupon(userCouponId);
    }

    /**
     * 获取当前用户的优惠券列表
     * @return 优惠券列表
     */
    @GetMapping("/user")
    @Operation(summary = "获取当前用户的优惠券列表")
    public List<UserCoupon> getUserCoupons() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return couponService.getUserCoupons(userId);
    }

    /**
     * 根据状态获取当前用户的优惠券列表
     * @param status 状态
     * @return 优惠券列表
     */
    @GetMapping("/user/status/{status}")
    @Operation(summary = "根据状态获取当前用户的优惠券列表")
    public List<UserCoupon> getUserCouponsByStatus(
            @Parameter(name = "status", description = "状态", required = true) @PathVariable Integer status) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return couponService.getUserCouponsByStatus(userId, status);
    }

}
