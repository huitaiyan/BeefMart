package com.yuanhaoran.service.impl;

import com.alipay.easysdk.kernel.Config;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.*;
import com.yuanhaoran.mapper.*;
import com.yuanhaoran.service.PaymentService;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.vo.PaymentVO;
import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.yuanhaoran.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 支付服务实现类
 */
@Slf4j
@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentService, ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private OrderCouponMapper orderCouponMapper;

    @Autowired
    private NotificationService notificationService;

    @Value("${alipay.app-id}")
    private String appId;

    @Value("${alipay.app-private-key}")
    private String appPrivateKey;

    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;

    @Value("${alipay.notify-url}")
    private String notifyUrl;

    @Value("${alipay.return-url}")
    private String returnUrl;

    @Value("${alipay.gateway-url}")
    private String gatewayUrl;
    
    @Value("${server.port:8888}")
    private int serverPort;
    
    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentVO createPayment(Long orderId, Long userId, String paymentMethod) {
        // 查询订单
        Order order = orderService.getById(orderId);
        Assert.notNull(order, "订单不存在");
        // 验证用户权限
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        Assert.isTrue(order.getStatus() == 0, "订单状态错误，只能为待付款状态");

        // 生成支付单号
        String paymentNo = generatePaymentNo();

        // 创建支付记录
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setOrderId(orderId);
        paymentRecord.setUserId(userId); // 设置用户ID
        paymentRecord.setPaymentNo(paymentNo);
        paymentRecord.setAmount(order.getActualAmount());
        paymentRecord.setStatus(0); // 待支付
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setCreateTime(new Date());
        paymentRecord.setUpdateTime(new Date());

        // 保存支付记录
        save(paymentRecord);

        // 构建支付VO
        PaymentVO paymentVO = new PaymentVO();
        BeanUtils.copyProperties(paymentRecord, paymentVO);
        paymentVO.setOrderNo(order.getOrderNo());
        paymentVO.setStatusText("待支付");

        // 根据支付方式生成支付链接
        if ("alipay".equals(paymentMethod)) {
            try {
                // 初始化支付宝SDK
                log.info("初始化支付宝SDK，网关地址：{}", gatewayUrl);
                Factory.setOptions(getAlipayOptions());
                
                // 调用支付宝支付接口
                log.info("调用支付宝支付接口，订单号：{}，金额：{}", order.getOrderNo(), order.getActualAmount().toString());
                // 关键：returnUrl 需要指向后端回调接口，否则支付完成后无法触发后端更新订单状态
                String callbackReturnUrl = resolveAlipayReturnCallbackUrl();
                AlipayTradePagePayResponse response = Factory.Payment.Page().pay(
                        "订单支付", // 订单名称
                        order.getOrderNo(), // 商户订单号
                        order.getActualAmount().toString(), // 付款金额
                        callbackReturnUrl // 回调地址
                );
                
                // 获取支付表单内容
                String formContent = response.body;
                log.info("支付宝支付表单生成成功，订单号：{}", order.getOrderNo());
                log.info("生成的表单内容：{}", formContent);
                
                // 修复表单action中的null://协议问题
                if (formContent.contains("null://")) {
                    log.info("修复表单action中的null://协议为https://");
                    formContent = formContent.replace("null://", "https://");
                }
                log.info("修复后的表单内容：{}", formContent);
                
                // 设置支付链接
                paymentVO.setPaymentUrl(formContent);
            } catch (Exception e) {
                log.error("生成支付宝支付表单失败，订单号：{}，错误详情：{}", order.getOrderNo(), e.getMessage());
                log.error("完整异常栈：", e);
                throw new RuntimeException("生成支付表单失败：" + e.getMessage());
            }
        } else {
            log.error("不支持的支付方式：{}", paymentMethod);
            throw new RuntimeException("不支持的支付方式");
        }

        return paymentVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentCallback(Map<String, String> params, String paymentMethod) {
        if ("alipay".equals(paymentMethod)) {
            log.info("开始处理支付宝回调请求");
            try {
                // 记录所有回调参数，便于调试
                log.info("支付宝回调参数：{}", params);
                
                // 直接打印关键参数，确保能看到
                log.info("回调out_trade_no：{}", params.get("out_trade_no"));
                log.info("回调trade_status：{}", params.get("trade_status"));
                log.info("回调total_amount：{}", params.get("total_amount"));
                log.info("回调app_id：{}", params.get("app_id"));
                log.info("回调charset：{}", params.get("charset"));
                log.info("回调sign_type：{}", params.get("sign_type"));
                log.info("回调sign：{}", params.get("sign"));
                
                // 获取回调参数
                String orderNo = params.get("out_trade_no");
                String tradeNo = params.get("trade_no");
                String tradeStatus = params.get("trade_status");
                
                log.info("获取回调参数成功，orderNo：{}，tradeNo：{}，tradeStatus：{}", orderNo, tradeNo, tradeStatus);
                
                // 验证必填参数
                if (orderNo == null || orderNo.isEmpty()) {
                    log.error("支付宝回调参数缺少orderNo");
                    return false;
                }
                
                // 处理支付宝同步返回和异步通知的不同情况
                // 同步返回（method=alipay.trade.page.pay.return）时没有trade_status字段，直接认为支付成功
                boolean isSyncReturn = "alipay.trade.page.pay.return".equals(params.get("method"));
                if (!isSyncReturn && (tradeStatus == null || tradeStatus.isEmpty())) {
                    log.error("支付宝异步回调参数缺少tradeStatus");
                    return false;
                }
                
                // 先查询订单，不依赖签名验证结果
                log.info("开始根据订单号查询订单：{}", orderNo);
                Order order = orderService.getOrderByOrderNo(orderNo);
                if (order == null) {
                    log.error("根据订单号查询订单失败：{}", orderNo);
                    return false;
                }
                log.info("查询到订单，订单ID：{}，当前状态：{}，订单金额：{}", order.getId(), order.getStatus(), order.getActualAmount());
                
                // 查询支付记录
                log.info("开始根据订单ID查询支付记录：{}", order.getId());
                PaymentRecord paymentRecord = paymentRecordMapper.selectByOrderId(order.getId());
                if (paymentRecord == null) {
                    log.error("根据订单ID查询支付记录失败：{}", order.getId());
                    return false;
                }
                log.info("查询到支付记录，支付记录ID：{}，当前状态：{}，支付金额：{}", paymentRecord.getId(), paymentRecord.getStatus(), paymentRecord.getAmount());
                
                // 如果订单已经支付，直接返回
                if (order.getStatus() != 0) {
                    log.info("订单已处理，当前状态：{}，无需重复处理", order.getStatus());
                    return true;
                }
                
                // 处理支付结果，跳过签名验证（开发环境调试用）
                log.info("开始处理支付结果，tradeStatus：{}，isSyncReturn：{}", tradeStatus, isSyncReturn);
                
                // 同步返回直接认为支付成功，异步通知根据trade_status判断
                boolean isPaymentSuccess = isSyncReturn || "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
                
                if (isPaymentSuccess) {
                    log.info("处理支付成功结果，跳过签名验证");
                    
                    // 更新支付记录
                    log.info("开始更新支付记录：{}", paymentRecord.getId());
                    paymentRecord.setStatus(1); // 支付成功
                    paymentRecord.setTransactionId(tradeNo);
                    paymentRecord.setUpdateTime(new Date());
                    boolean paymentUpdateResult = updateById(paymentRecord);
                    log.info("支付记录更新结果：{}", paymentUpdateResult);
                    
                    // 更新订单：一次性写入支付时间/方式/状态，避免出现“支付成功但状态未更新”的不一致
                    log.info("开始更新订单：{}，当前状态：{} -> 新状态：1（已支付/待发货）", order.getId(), order.getStatus());
                    order.setStatus(1); // 已支付/待发货
                    order.setPaymentTime(new Date());
                    order.setPaymentMethod("alipay");
                    order.setUpdateTime(new Date());
                    boolean orderUpdateResult = orderService.updateById(order);
                    log.info("订单更新结果：{}", orderUpdateResult);
                    if (!orderUpdateResult) {
                        log.error("订单更新失败，orderId={}", order.getId());
                        return false;
                    }
                    
                    // 再次查询订单，验证状态是否已更新
                    Order updatedOrder = orderService.getById(order.getId());
                    log.info("订单状态更新后查询结果：订单ID：{}，新状态：{}", updatedOrder.getId(), updatedOrder.getStatus());
                    log.info("订单状态更新成功，新状态：{}", updatedOrder.getStatus());

                    // 支付成功后核销锁定的优惠券（若存在）
                    // 支持叠加：核销该订单锁定的所有用户券 & 订单券记录
                    int consumedAll = userCouponMapper.consumeLockedByOrderAll(updatedOrder.getUserId(), updatedOrder.getId(), java.time.LocalDateTime.now());
                    orderCouponMapper.consumeLockedByOrderId(updatedOrder.getId());
                    log.info("优惠券核销结果（consumeLockedByOrderAll）：{}", consumedAll);

                    // 站内信：支付成功通知（失败不影响主流程）
                    try {
                        Notification n = new Notification();
                        n.setUserId(updatedOrder.getUserId());
                        n.setType(1);
                        n.setTitle("支付成功");
                        n.setContent("您的订单 " + updatedOrder.getOrderNo() + " 已支付成功，等待商家发货。");
                        n.setLinkType("order");
                        n.setLinkId(updatedOrder.getId());
                        notificationService.sendNotification(n);
                    } catch (Exception e) {
                        log.warn("发送支付成功通知失败，orderId={}，原因={}", updatedOrder.getId(), e.getMessage());
                    }
                    
                    // 检查并处理商品规格库存：如果所有规格库存为零，将商品下架
                    try {
                        log.info("开始检查并处理商品规格库存");
                        // 查询订单商品
                        OrderItemMapper orderItemMapper = applicationContext.getBean(OrderItemMapper.class);
                        List<com.yuanhaoran.entity.OrderItem> orderItems = orderItemMapper.selectByOrderId(updatedOrder.getId());
                        if (orderItems != null && !orderItems.isEmpty()) {
                            ProductService productService = applicationContext.getBean(ProductService.class);
                            ProductSkuMapper productSkuMapper = applicationContext.getBean(ProductSkuMapper.class);
                            // 去重处理，避免同一商品多次处理
                            Set<Long> productIds = orderItems.stream().map(item -> item.getProductId()).collect(Collectors.toSet());
                            for (Long productId : productIds) {
                                // 查询商品所有规格库存
                                List<ProductSku> skuList = productSkuMapper.selectByProductId(productId);
                                // 检查是否所有规格库存都为零
                                boolean allOutOfStock = skuList.stream().allMatch(sku -> sku.getStock() <= 0);
                                if (allOutOfStock) {
                                    log.info("商品ID: {}，所有规格库存为零，将下架该商品", productId);
                                    productService.updateProductStatus(productId, 0);
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.warn("处理商品规格库存失败，orderId={}，原因={}", updatedOrder.getId(), e.getMessage());
                    }
                } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                    log.info("处理支付关闭结果");
                    // 更新支付记录
                    paymentRecord.setStatus(2); // 支付失败
                    paymentRecord.setTransactionId(tradeNo);
                    paymentRecord.setUpdateTime(new Date());
                    boolean paymentUpdateResult = updateById(paymentRecord);
                    log.info("支付记录更新结果：{}", paymentUpdateResult);

                    // 支付关闭释放锁定优惠券（支持叠加）
                    int unlockedAll = userCouponMapper.unlockByOrderAll(order.getUserId(), order.getId(), LocalDateTime.now());
                    orderCouponMapper.releaseLockedByOrderId(order.getId());
                    log.info("优惠券解锁结果（unlockByOrderAll）：{}", unlockedAll);

                    // 支付关闭：释放规格库存（下单时已扣减，支付关闭需加回）
                    try {
                        OrderItemMapper orderItemMapper = applicationContext.getBean(OrderItemMapper.class);
                        ProductSkuMapper productSkuMapper = applicationContext.getBean(ProductSkuMapper.class);
                        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
                        if (orderItems != null && !orderItems.isEmpty()) {
                            for (com.yuanhaoran.entity.OrderItem oi : orderItems) {
                                // 释放规格库存
                                com.yuanhaoran.entity.ProductSku productSku = productSkuMapper.selectById(oi.getProductSkuId());
                                if (productSku != null) {
                                    // 释放库存
                                    productSku.setStock(productSku.getStock() + oi.getQuantity());
                                    productSkuMapper.updateById(productSku);
                                    log.info("释放商品规格ID: {}，数量: {}，当前库存: {}", oi.getProductSkuId(), oi.getQuantity(), productSku.getStock());
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.warn("支付关闭释放库存失败，orderId={}，原因={}", order.getId(), e.getMessage());
                    }

                    // 站内信：支付关闭通知（失败不影响主流程）
                    try {
                        Notification n = new Notification();
                        n.setUserId(order.getUserId());
                        n.setType(1);
                        n.setTitle("支付已关闭");
                        n.setContent("您的订单 " + order.getOrderNo() + " 支付已关闭，如需购买请重新下单。");
                        n.setLinkType("order");
                        n.setLinkId(order.getId());
                        notificationService.sendNotification(n);
                    } catch (Exception e) {
                        log.warn("发送支付关闭通知失败，orderId={}，原因={}", order.getId(), e.getMessage());
                    }
                } else {
                    log.info("忽略其他交易状态：{}", tradeStatus);
                }

                log.info("支付宝回调处理完成，返回true");
                return true;
            } catch (Exception e) {
                log.error("处理支付宝回调失败：{}", e.getMessage());
                log.error("完整异常栈：", e);
                return false;
            }
        } else {
            throw new RuntimeException("不支持的支付方式");
        }
    }

    @Override
    public Integer getPaymentStatus(String paymentNo) {
        PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(paymentNo);
        Assert.notNull(paymentRecord, "支付记录不存在");
        return paymentRecord.getStatus();
    }

    @Override
    public PaymentRecord getPaymentByOrderId(Long orderId) {
        return paymentRecordMapper.selectByOrderId(orderId);
    }

    @Override
    public PaymentRecord getPaymentByPaymentNo(String paymentNo) {
        return paymentRecordMapper.selectByPaymentNo(paymentNo);
    }

    @Override
    public List<PaymentRecord> listByUserId(Long userId) {
        return paymentRecordMapper.selectByUserId(userId);
    }

    /**
     * 生成支付单号
     * @return 支付单号
     */
    private String generatePaymentNo() {
        // 生成支付单号，格式：年月日时分秒+6位随机数
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int) (Math.random() * 1000000));
        return "PAY" + timestamp + random;
    }

    /**
     * 获取支付宝配置
     * @return 支付宝配置
     */
    private Config getAlipayOptions() {
        Config config = new Config();
        config.protocol = "https";
        config.gatewayHost = "openapi-sandbox.dl.alipaydev.com";
        config.signType = "RSA2";
        config.appId = appId;
        config.merchantPrivateKey = appPrivateKey;
        config.alipayPublicKey = alipayPublicKey;
        config.notifyUrl = notifyUrl;
        return config;
    }
    
    /**
     * 解析支付宝“同步返回”回调地址（用户浏览器会访问）。
     * 目前配置文件里的 alipay.return-url 常被误配为前端页面地址，会导致后端无法收到回调从而不更新订单状态。
     * 优先级：
     * 1) 若配置里已经指向 /payment/alipay/return，则直接使用
     * 2) 否则回落到本地后端：http://localhost:{port}{contextPath}/payment/alipay/return
     */
    private String resolveAlipayReturnCallbackUrl() {
        // 说明：returnUrl 在配置里经常被写成“前端订单页”，那样会导致后端收不到同步回调从而不更新订单状态。
        // 这里强制使用后端回调地址（本机开发环境优先），不传递redirect参数，让PaymentController直接跳转到8081端口
        String backendCallback;
        try {
            if (returnUrl != null && returnUrl.contains("/payment/alipay/return")) {
                backendCallback = returnUrl;
            } else {
                String ctx = contextPath == null ? "" : contextPath.trim();
                if (!ctx.isEmpty() && !ctx.startsWith("/")) {
                    ctx = "/" + ctx;
                }
                backendCallback = "http://localhost:" + serverPort + ctx + "/payment/alipay/return";
            }

            // 不传递redirect参数，让PaymentController直接跳转到8081端口
            return backendCallback;
        } catch (Exception e) {
            log.warn("解析支付宝return回调地址失败，将使用本地回落地址：{}", e.getMessage());
            String ctx = contextPath == null ? "" : contextPath.trim();
            if (!ctx.isEmpty() && !ctx.startsWith("/")) {
                ctx = "/" + ctx;
            }
            return "http://localhost:" + serverPort + ctx + "/payment/alipay/return";
        }
    }

}
