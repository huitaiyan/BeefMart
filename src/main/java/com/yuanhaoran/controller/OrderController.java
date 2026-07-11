package com.yuanhaoran.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.dto.OrderCreateDTO;
import com.yuanhaoran.dto.ShipOrderDTO;
import com.yuanhaoran.vo.OrderVO;
import com.yuanhaoran.vo.OrderExportVO;
import com.yuanhaoran.entity.Order;
import com.yuanhaoran.entity.Address;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/order")
@Tag(name = "订单管理")
@Validated
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private AddressService addressService;

    /**
     * 导出订单 Excel（用户导出自己的订单）
     */
    @GetMapping("/export")
    @Operation(summary = "导出我的订单")
    public void exportOrders(
            @RequestParam(required = false) Integer status,
            HttpServletResponse response) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();
            List<OrderExportVO> list = orderService.exportOrders(userId, status);
            writeExcel(response, list, "我的订单");
        } catch (Exception e) {
            log.error("导出订单失败", e);
        }
    }

    /**
     * 管理员导出所有订单
     */
    @GetMapping("/admin/export")
    @Operation(summary = "管理员导出所有订单")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')")
    public void exportAllOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) {
        try {
            List<OrderExportVO> list = orderService.exportAllOrders(status, keyword);
            writeExcel(response, list, "订单列表");
        } catch (Exception e) {
            log.error("导出订单失败", e);
        }
    }

    /**
     * 生成 Excel 文件并写入响应
     */
    private void writeExcel(HttpServletResponse response, List<OrderExportVO> list, String sheetName) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);

            // 表头
            String[] headers = {"订单号", "用户名", "商品总价", "实付金额", "订单状态", "支付方式", "支付时间",
                    "收货人", "收货电话", "收货地址", "物流公司", "物流单号", "商品信息", "备注", "创建时间"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 数据行
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < list.size(); i++) {
                OrderExportVO vo = list.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(vo.getOrderNo() != null ? vo.getOrderNo() : "");
                row.createCell(1).setCellValue(vo.getUsername() != null ? vo.getUsername() : "");
                row.createCell(2).setCellValue(vo.getTotalAmount() != null ? vo.getTotalAmount().doubleValue() : 0);
                row.createCell(3).setCellValue(vo.getActualAmount() != null ? vo.getActualAmount().doubleValue() : 0);
                row.createCell(4).setCellValue(vo.getStatusText() != null ? vo.getStatusText() : "");
                row.createCell(5).setCellValue(vo.getPaymentMethod() != null ? vo.getPaymentMethod() : "");
                row.createCell(6).setCellValue(vo.getPaymentTime() != null ? sdf.format(vo.getPaymentTime()) : "");
                row.createCell(7).setCellValue(vo.getConsignee() != null ? vo.getConsignee() : "");
                row.createCell(8).setCellValue(vo.getConsigneePhone() != null ? vo.getConsigneePhone() : "");
                row.createCell(9).setCellValue(vo.getConsigneeAddress() != null ? vo.getConsigneeAddress() : "");
                row.createCell(10).setCellValue(vo.getLogisticsCompany() != null ? vo.getLogisticsCompany() : "");
                row.createCell(11).setCellValue(vo.getLogisticsNo() != null ? vo.getLogisticsNo() : "");
                row.createCell(12).setCellValue(vo.getProductNames() != null ? vo.getProductNames() : "");
                row.createCell(13).setCellValue(vo.getRemark() != null ? vo.getRemark() : "");
                row.createCell(14).setCellValue(vo.getCreateTime() != null ? sdf.format(vo.getCreateTime()) : "");
            }

            // 自适应列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" +
                    java.net.URLEncoder.encode(sheetName + ".xlsx", "UTF-8"));
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            log.error("生成 Excel 失败", e);
        }
    }

    /**
     * 创建订单
     * @param orderCreateDTO 订单创建信息
     * @return 订单信息
     */
    @PostMapping
    @Operation(summary = "创建订单")
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        // 从SecurityContext中获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 检查用户是否已认证
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
        }
        // 检查principal是否为CustomUserDetails类型
        if (!(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("认证信息无效");
        }
        // 从CustomUserDetails中获取用户ID
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();
        OrderVO orderVO = orderService.createOrder(userId, orderCreateDTO);
        return ResponseEntity.ok(orderVO);
    }

    /**
     * 获取订单详情
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取订单详情")
    public ResponseEntity<?> getOrderDetail(@PathVariable Long id) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            OrderVO orderVO = orderService.getOrderDetail(id, userId);
            return ResponseEntity.ok(orderVO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("订单不存在或无权查看");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("获取订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单列表
     * @param page 当前页码
     * @param size 每页大小
     * @param status 订单状态
     * @return 订单列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取订单列表")
    public ResponseEntity<?> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            Page<Order> pageObj = new Page<>(page, size);
            return ResponseEntity.ok(orderService.getOrderPage(pageObj, userId, status));
        } catch (Exception e) {
            log.error("获取订单列表失败：{}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     * @param id 订单ID
     * @return 取消结果
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消订单")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        boolean result = orderService.cancelOrder(id, userId);
        return ResponseEntity.ok(result);
    }

    /**
     * 确认收货
     * @param id 订单ID
     * @return 确认结果
     */
    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认收货")
    public ResponseEntity<?> confirmReceipt(@PathVariable Long id) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        boolean result = orderService.confirmReceipt(id, userId);
        return ResponseEntity.ok(result);
    }

    /**
     * 管理员获取订单列表（支持按单号或用户名模糊查询）
     * @param page 当前页码
     * @param size 每页大小
     * @param status 订单状态（可选）
     * @param keyword 关键词：订单号或用户名，支持模糊查询；也可匹配收货人姓名
     * @return 订单列表
     */
    @GetMapping("/admin/list")
    @Operation(summary = "管理员/商家查看订单列表（支持按单号/用户名模糊查询）")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')")
    public ResponseEntity<?> getAdminOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @io.swagger.v3.oas.annotations.Parameter(description = "订单号或用户名，支持模糊查询；可选") @RequestParam(required = false) String keyword) {
        // 商家只能查看待发货订单（status=1），其他状态不可查看
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            boolean isMerchantOnly = auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_MERCHANT".equals(a.getAuthority()))
                && !auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (isMerchantOnly) {
                status = 1;
            }
        }
        Page<Order> pageObj = new Page<>(page, size);
        return ResponseEntity.ok(orderService.getAdminOrderPage(pageObj, status, keyword));
    }

    /**
     * 管理员发货
     * @param id 订单ID
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     * @return 发货结果
     */
    @PutMapping("/admin/{id}/ship")
    @Operation(summary = "商家发货（仅商家角色可操作，管理员仅可查看订单）")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> shipOrder(@PathVariable Long id, @Valid @RequestBody ShipOrderDTO dto) {
        boolean result = orderService.shipOrder(id, dto);
        return ResponseEntity.ok(result);
    }

    /**
     * 支付订单
     * @param id 订单ID
     * @return 支付信息
     */
    @PutMapping("/{id}/pay")
    @Operation(summary = "支付订单")
    public ResponseEntity<?> payOrder(@PathVariable Long id) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            Object paymentInfo = orderService.payOrder(id, userId);
            return ResponseEntity.ok(paymentInfo);
        } catch (Exception e) {
            log.error("支付订单失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("支付失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动更新订单状态为待收货（测试用）
     * @param id 订单ID
     * @return 更新结果
     */
    @PutMapping("/{id}/update-status-to-shipped")
    @Operation(summary = "手动更新订单状态为待收货")
    public ResponseEntity<?> updateOrderStatusToShipped(@PathVariable Long id) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            // 查询订单
            Order order = orderService.getById(id);
            Assert.notNull(order, "订单不存在");
            Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
            
            // 更新订单状态为待收货
            order.setStatus(2); // 待收货
            order.setPaymentTime(new Date());
            order.setUpdateTime(new Date());
            orderService.updateById(order);
            
            return ResponseEntity.ok("订单状态已更新为待收货");
        } catch (Exception e) {
            log.error("更新订单状态失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动更新订单状态为已支付（测试用）
     * @param id 订单ID
     * @return 更新结果
     */
    @PutMapping("/{id}/update-status-to-paid")
    @Operation(summary = "手动更新订单状态为已支付")
    public ResponseEntity<?> updateOrderStatusToPaid(@PathVariable Long id) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            // 查询订单
            Order order = orderService.getById(id);
            Assert.notNull(order, "订单不存在");
            Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
            
            // 更新订单状态为已支付
            order.setStatus(1); // 已支付
            order.setPaymentTime(new Date());
            order.setUpdateTime(new Date());
            orderService.updateById(order);
            
            return ResponseEntity.ok("订单状态已更新为已支付");
        } catch (Exception e) {
            log.error("更新订单状态失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除订单
     * @param id 订单ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            // 查询订单
            Order order = orderService.getById(id);
            Assert.notNull(order, "订单不存在");
            Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
            
            // 只允许删除已取消的订单（待付款订单不能删除）
            Assert.isTrue(order.getStatus() == 5, "只有已取消的订单可以删除");
            
            // 软删除：用户侧标记删除，管理员仍可见
            orderService.markUserDeleted(id, userId);
            
            return ResponseEntity.ok("订单已删除");
        } catch (Exception e) {
            log.error("删除订单失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新订单地址
     * @param id 订单ID
     * @param addressId 新的地址ID
     * @return 更新结果
     */
    @PutMapping("/{id}/address")
    @Operation(summary = "更新订单地址")
    public ResponseEntity<?> updateOrderAddress(@PathVariable Long id, @RequestParam Long addressId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            // 查询订单
            Order order = orderService.getById(id);
            Assert.notNull(order, "订单不存在");
            Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
            // 只有待付款的订单才能修改地址
            Assert.isTrue(order.getStatus() == 0, "只有待付款的订单才能修改地址");
            
            // 查询新的地址信息
            Address address = addressService.getAddressById(userId, addressId);
            Assert.notNull(address, "地址不存在");
            
            // 更新订单地址
            order.setShippingAddressId(addressId);
            order.setConsignee(address.getConsignee());
            order.setConsigneePhone(address.getPhone());
            order.setConsigneeAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
            order.setUpdateTime(new Date());
            orderService.updateById(order);
            
            return ResponseEntity.ok("地址更新成功");
        } catch (Exception e) {
            log.error("更新订单地址失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新失败：" + e.getMessage());
        }
    }

    /**
     * 待付款订单在详情页选择/取消优惠券
     * @param id 订单ID
     * @param couponId 优惠券模板ID（为空表示取消）
     * @return 更新结果
     */
    @PutMapping("/{id}/coupon")
    @Operation(summary = "更新订单优惠券（待付款）")
    public ResponseEntity<?> updateOrderCoupon(@PathVariable Long id, @RequestParam(required = false) Long couponId) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();
            boolean ok = orderService.updateOrderCoupon(id, userId, couponId);
            return ResponseEntity.ok(ok);
        } catch (Exception e) {
            log.error("更新订单优惠券失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 待付款订单：更新优惠券（支持叠加，最多2张）
     * @param id 订单ID
     * @param couponIds 优惠券模板ID列表（为空表示取消）
     * @return 更新结果
     */
    @PutMapping("/{id}/coupons")
    @Operation(summary = "更新订单优惠券（待付款，支持叠加）")
    public ResponseEntity<?> updateOrderCoupons(@PathVariable Long id, @RequestParam(required = false) java.util.List<Long> couponIds) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();
            boolean ok = orderService.updateOrderCoupons(id, userId, couponIds);
            return ResponseEntity.ok(ok);
        } catch (Exception e) {
            log.error("更新订单优惠券(叠加)失败，订单ID：{}", id, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

}