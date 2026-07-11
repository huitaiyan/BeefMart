package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Order;
import com.yuanhaoran.dto.OrderCreateDTO;
import com.yuanhaoran.dto.ShipOrderDTO;
import com.yuanhaoran.vo.OrderVO;
import com.yuanhaoran.vo.OrderExportVO;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     * @param userId 用户ID
     * @param orderCreateDTO 订单创建信息
     * @return 订单信息
     */
    OrderVO createOrder(Long userId, OrderCreateDTO orderCreateDTO);

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    OrderVO getOrderDetail(Long orderId, Long userId);

    /**
     * 分页查询订单
     * @param page 分页对象
     * @param userId 用户ID
     * @param status 订单状态
     * @return 分页结果
     */
    IPage<OrderVO> getOrderPage(Page<Order> page, Long userId, Integer status);

    /**
     * 分页查询所有订单（管理员）
     * @param page 分页对象
     * @param status 订单状态
     * @param keyword 关键词
     * @return 分页结果
     */
    IPage<OrderVO> getAdminOrderPage(Page<Order> page, Integer status, String keyword);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否取消成功
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 确认收货
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否确认成功
     */
    boolean confirmReceipt(Long orderId, Long userId);

    /**
     * 完成订单（评价完成后）
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否完成成功
     */
    boolean completeOrder(Long orderId, Long userId);

    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param status 订单状态
     * @return 是否更新成功
     */
    boolean updateOrderStatus(Long orderId, Integer status);

    /**
     * 发货（支持快递站、发货人信息）
     * @param orderId 订单ID
     * @param dto 发货信息：物流公司、运单号、快递站、发货人姓名/电话/地址
     * @return 是否发货成功
     */
    boolean shipOrder(Long orderId, ShipOrderDTO dto);

    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @param userId 用户ID
     * @return 订单信息
     */
    Order getOrderByOrderNo(String orderNo, Long userId);
    
    /**
     * 根据订单号查询订单（用于支付回调）
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getOrderByOrderNo(String orderNo);

    /**
     * 支付订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 支付信息
     */
    Object payOrder(Long orderId, Long userId);

    /**
     * 自动取消超时未支付订单（系统任务用）。
     * - 仅处理 status=0 的订单
     * - 释放库存
     * - 释放锁定优惠券（仅锁定状态会被释放）
     *
     * @param timeoutMinutes 超时分钟数（例如30）
     * @return 实际取消订单数量
     */
    int cancelExpiredUnpaidOrders(int timeoutMinutes);

    /**
     * 待付款订单在详情页选择/取消优惠券
     * - 仅允许订单状态为0（待付款）
     * - 会解锁旧券（仅锁定券会被释放）
     * - 会锁定新券（将用户券置为锁定状态并绑定订单）
     * - 会重新计算 actualAmount
     *
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param couponId 优惠券模板ID（为空表示取消优惠券）
     * @return 是否更新成功
     */
    boolean updateOrderCoupon(Long orderId, Long userId, Long couponId);

    /**
     * 待付款订单在详情页选择/取消优惠券（支持最小风险叠加：最多2张）
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param couponIds 优惠券模板ID列表（为空表示取消全部）
     * @return 是否更新成功
     */
    boolean updateOrderCoupons(Long orderId, Long userId, java.util.List<Long> couponIds);

    /**
     * 用户侧软删除订单：用户列表中不展示，管理员仍可见
     * @param orderId 订单ID
     * @param userId 用户ID
     */
    void markUserDeleted(Long orderId, Long userId);

    /**
     * 是否存在未完成订单（未支付、待发货、待收货）
     * 用于删除/注销用户前校验：有此类型订单则不允许删除或注销
     * @param userId 用户ID
     * @return true 表示存在 status 为 0/1/2 的订单
     */
    boolean hasUnfinishedOrders(Long userId);

    /**
     * 导出订单（用户导出自己的订单）
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 导出VO列表
     */
    List<OrderExportVO> exportOrders(Long userId, Integer status);

    /**
     * 导出所有订单（管理员）
     * @param status 订单状态（可选）
     * @param keyword 关键词（可选）
     * @return 导出VO列表
     */
    List<OrderExportVO> exportAllOrders(Integer status, String keyword);

}