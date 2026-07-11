package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.PaymentRecord;

import java.util.List;

/**
 * 支付记录Mapper接口
 */
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    /**
     * 根据订单ID查询支付记录
     * @param orderId 订单ID
     * @return 支付记录
     */
    PaymentRecord selectByOrderId(Long orderId);

    /**
     * 根据支付单号查询支付记录
     * @param paymentNo 支付单号
     * @return 支付记录
     */
    PaymentRecord selectByPaymentNo(String paymentNo);

    /**
     * 根据交易ID查询支付记录
     * @param transactionId 交易ID
     * @return 支付记录
     */
    PaymentRecord selectByTransactionId(String transactionId);

    /**
     * 根据用户ID查询支付记录
     * @param userId 用户ID
     * @return 支付记录列表
     */
    List<PaymentRecord> selectByUserId(Long userId);

}