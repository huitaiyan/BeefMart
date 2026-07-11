package com.yuanhaoran.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yuanhaoran.entity.Order;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.vo.admin.AdminStatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/stats")
@Tag(name = "管理员-数据统计")
@PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')")
public class AdminStatsController {

    @Autowired private UserService userService;
    @Autowired private ProductService productService;
    @Autowired private OrderService orderService;

    @GetMapping("/overview")
    @Operation(summary = "概览统计（支持时间筛选）")
    public ResponseEntity<?> overview(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        AdminStatsVO vo = new AdminStatsVO();
        vo.setUsersTotal(userService.count());
        vo.setProductsTotal(productService.count());

        QueryWrapper<Order> qw = new QueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) qw.ge("create_time", startDate + " 00:00:00");
        if (endDate != null && !endDate.isEmpty()) qw.le("create_time", endDate + " 23:59:59");

        vo.setOrdersTotal(orderService.count(qw));
        vo.setOrdersPending(countStatus(qw, 0));
        vo.setOrdersPaid(countStatus(qw, 1));
        vo.setOrdersShipped(countStatus(qw, 2));
        vo.setOrdersToReview(countStatus(qw, 3));
        vo.setOrdersCompleted(countStatus(qw, 4));
        vo.setOrdersCancelled(countStatus(qw, 5));

        QueryWrapper<Order> amountQw = qw.clone();
        amountQw.select("IFNULL(SUM(actual_amount),0) AS totalAmount");
        amountQw.in("status", Arrays.asList(1, 2, 3, 4));
        List<Object> rows = orderService.listObjs(amountQw);
        BigDecimal sum = BigDecimal.ZERO;
        if (rows != null && !rows.isEmpty() && rows.get(0) != null) {
            try { sum = new BigDecimal(rows.get(0).toString()); } catch (Exception ignored) {}
        }
        vo.setPaidAmountTotal(sum);
        return ResponseEntity.ok(vo);
    }

    private long countStatus(QueryWrapper<Order> template, int status) {
        QueryWrapper<Order> qw = template.clone();
        qw.eq("status", status);
        return orderService.count(qw);
    }
}
