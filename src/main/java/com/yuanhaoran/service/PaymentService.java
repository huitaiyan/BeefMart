package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.PaymentRecord;
import com.yuanhaoran.vo.PaymentVO;

import java.util.List;
import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService extends IService<PaymentRecord> {

    /**
     * 创建支付
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param paymentMethod 支付方式
     * @return 支付信息
     */
    PaymentVO createPayment(Long orderId, Long userId, String paymentMethod);

    /**
     * 处理支付回调
     * @param params 回调参数
     * @param paymentMethod 支付方式
     * @return 处理结果
     */
    boolean handlePaymentCallback(Map<String, String> params, String paymentMethod);

    /**
     * 查询支付状态
     * @param paymentNo 支付单号
     * @return 支付状态
     */
    Integer getPaymentStatus(String paymentNo);

    /**
     * 根据订单ID查询支付记录
     * @param orderId 订单ID
     * @return 支付记录
     */
    PaymentRecord getPaymentByOrderId(Long orderId);

    /**
     * 根据支付单号查询支付记录
     * @param paymentNo 支付单号
     * @return 支付记录
     */
    PaymentRecord getPaymentByPaymentNo(String paymentNo);

    /**
     * 根据用户ID查询支付记录
     * @param userId 用户ID
     * @return 支付记录列表
     */
    List<PaymentRecord> listByUserId(Long userId);

}