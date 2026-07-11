package com.yuanhaoran.controller.admin;

import com.yuanhaoran.annotation.OperationLog;
import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.service.CouponService;
import com.yuanhaoran.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/coupon")
@Tag(name = "管理员-优惠券管理")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCouponController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired private CouponService couponService;
    @Autowired private NotificationService notificationService;

    @GetMapping
    @Operation(summary = "获取优惠券列表")
    public ResponseEntity<List<Coupon>> list() {
        return ResponseEntity.ok(couponService.list());
    }

    @PostMapping
    @Operation(summary = "新增优惠券")
    @OperationLog(module = "优惠券管理", description = "新增优惠券")
    public ResponseEntity<?> create(@Valid @RequestBody Coupon coupon) {
        boolean ok = couponService.createCoupon(coupon);
        if (ok) {
            try {
                String name = coupon.getName() != null ? coupon.getName() : "新优惠券";
                String start = coupon.getStartTime() != null ? coupon.getStartTime().format(FMT) : "-";
                String end = coupon.getEndTime() != null ? coupon.getEndTime().format(FMT) : "-";
                notificationService.sendAnnouncementToAllUsers("新优惠券通知",
                        String.format("优惠券名称：%s，有效时间：%s ~ %s", name, start, end));
                log.info("管理员新增优惠券已通知全部用户");
            } catch (Exception e) {
                log.warn("发送优惠券通知失败: {}", e.getMessage());
            }
        }
        return ResponseEntity.ok(ok);
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "修改优惠券状态")
    @OperationLog(module = "优惠券管理", description = "修改优惠券状态")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean ok = couponService.updateCouponStatus(id, status);
        return ResponseEntity.ok(ok);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除优惠券")
    @OperationLog(module = "优惠券管理", description = "删除优惠券")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Coupon c = couponService.getById(id);
        if (c == null) return ResponseEntity.badRequest().body("优惠券不存在");
        if (c.getReceivedCount() != null && c.getReceivedCount() > 0) {
            return ResponseEntity.badRequest().body("该优惠券已被" + c.getReceivedCount() + "人领取，无法删除");
        }
        couponService.removeById(id);
        return ResponseEntity.ok(true);
    }
}
