package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.*;
import com.yuanhaoran.mapper.OrderMapper;
import com.yuanhaoran.mapper.OrderItemMapper;
import com.yuanhaoran.mapper.ReviewMapper;
import com.yuanhaoran.mapper.UserCouponMapper;
import com.yuanhaoran.mapper.PaymentRecordMapper;
import com.yuanhaoran.mapper.OrderCouponMapper;
import com.yuanhaoran.mapper.ProductSkuMapper;
import com.yuanhaoran.service.NotificationService;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.service.CartService;
import com.yuanhaoran.dto.OrderCreateDTO;
import com.yuanhaoran.dto.ShipOrderDTO;
import com.yuanhaoran.vo.OrderVO;
import com.yuanhaoran.vo.OrderExportVO;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.vo.PaymentVO;
import com.yuanhaoran.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private AddressService addressService;
    
    @Autowired
    private CartService cartService;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private OrderCouponMapper orderCouponMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, OrderCreateDTO orderCreateDTO) {
        // 生成订单号
        String orderNo = generateOrderNo();

        // 计算订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // 验证商品库存并计算总金额
        for (OrderCreateDTO.OrderItemDTO itemDTO : orderCreateDTO.getItems()) {
            // 查询商品信息
            Product product = productService.getById(itemDTO.getProductId());
            Assert.notNull(product, "商品不存在");
            
            // 处理规格库存
            ProductSku productSku = null;
            if (itemDTO.getSkuId() != null) {
                // 查询指定规格
                productSku = productSkuMapper.selectById(itemDTO.getSkuId());
                Assert.notNull(productSku, "商品规格不存在");
                // 检查规格库存
                Assert.isTrue(productSku.getStock() >= itemDTO.getQuantity(), "商品" + product.getName() + "（" + productSku.getSkuName() + "）库存不足，当前库存：" + productSku.getStock() + "，请求数量：" + itemDTO.getQuantity());
            } else {
                // 无指定规格，使用默认规格（第一个规格）
                List<ProductSku> skuList = productSkuMapper.selectByProductId(product.getId());
                Assert.notEmpty(skuList, "商品未设置规格");
                productSku = skuList.get(0);
                // 检查规格库存
                Assert.isTrue(productSku.getStock() >= itemDTO.getQuantity(), "商品" + product.getName() + "（" + productSku.getSkuName() + "）库存不足，当前库存：" + productSku.getStock() + "，请求数量：" + itemDTO.getQuantity());
            }

            // 计算金额
            BigDecimal itemAmount = productSku.getPrice().multiply(new BigDecimal(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);

            // 创建订单商品
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(itemDTO.getProductId());
            orderItem.setProductSkuId(productSku.getId());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(productSku.getPrice());
            // 设置商品名称和图片
            orderItem.setProductName(product.getName());
            orderItem.setImage(product.getImage());
            orderItem.setSkuName(productSku.getSkuName());
            orderItems.add(orderItem);

            // 锁定规格库存
            productSku.setStock(productSku.getStock() - itemDTO.getQuantity());
            productSkuMapper.updateById(productSku);
        }

        // 计算实际支付金额（支持最小风险叠加：最多2张，且折扣券互斥）
        LocalDateTime now = LocalDateTime.now();
        BigDecimal actualAmount = totalAmount;

        // 兼容：couponIds 优先，其次 couponId
        LinkedHashSet<Long> selectedCouponIds = new LinkedHashSet<>();
        if (orderCreateDTO.getCouponIds() != null) {
            for (Long cid : orderCreateDTO.getCouponIds()) {
                if (cid != null) selectedCouponIds.add(cid);
            }
        }
        if (selectedCouponIds.isEmpty() && orderCreateDTO.getCouponId() != null) {
            selectedCouponIds.add(orderCreateDTO.getCouponId());
        }

        // 预先计算商品小计（用于指定商品券）
        Map<Long, BigDecimal> productSubtotals = new HashMap<>();
        for (OrderItem oi : orderItems) {
            BigDecimal line = oi.getPrice().multiply(new BigDecimal(oi.getQuantity()));
            productSubtotals.merge(oi.getProductId(), line, BigDecimal::add);
        }

        // 计算优惠
        List<com.yuanhaoran.entity.UserCoupon> couponsToApply = new ArrayList<>();
        for (Long cid : selectedCouponIds) {
            UserCoupon uc = userCouponMapper.selectUnusedByUserIdAndCouponId(userId, cid);
            Assert.notNull(uc, "优惠券不可用（未领取/已使用/已被占用）");
            couponsToApply.add(uc);
        }

        // 规则：最多2张；折扣券与满减券互斥（折扣券只能单独用）；叠加仅允许(指定商品券 + 全场券)
        Assert.isTrue(couponsToApply.size() <= 2, "每单最多使用2张优惠券");
        boolean hasDiscountType = couponsToApply.stream().anyMatch(c -> c.getType() != null && c.getType() == 2);
        if (hasDiscountType) {
            Assert.isTrue(couponsToApply.size() == 1, "折扣券不能与其他优惠券叠加");
        } else if (couponsToApply.size() == 2) {
            long scopeGlobal = couponsToApply.stream().filter(c -> c.getScopeType() == null || c.getScopeType() == 0).count();
            long scopeProduct = couponsToApply.stream().filter(c -> c.getScopeType() != null && c.getScopeType() == 1).count();
            Assert.isTrue(scopeGlobal == 1 && scopeProduct == 1, "叠加仅支持：1张全场券 + 1张指定商品券");
        }

        // 时间窗校验
        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            Assert.isTrue(c.getExpireTime() != null && !now.isAfter(c.getExpireTime()), "优惠券已过期");
            Assert.isTrue(c.getStartTime() != null && !now.isBefore(c.getStartTime()), "优惠券未到可用时间");
            Assert.isTrue(c.getEndTime() != null && !now.isAfter(c.getEndTime()), "优惠券已结束");
        }

        // 固定顺序：先指定商品券，再全场券（避免争议）
        couponsToApply.sort((a, b) -> {
            int sa = (a.getScopeType() != null && a.getScopeType() == 1) ? 0 : 1;
            int sb = (b.getScopeType() != null && b.getScopeType() == 1) ? 0 : 1;
            return Integer.compare(sa, sb);
        });

        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<com.yuanhaoran.entity.OrderCoupon> orderCouponsToInsert = new ArrayList<>();
        BigDecimal remainingPayable = totalAmount;

        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            BigDecimal applicable = totalAmount;
            if (c.getScopeType() != null && c.getScopeType() == 1 && c.getProductId() != null) {
                applicable = productSubtotals.getOrDefault(c.getProductId(), BigDecimal.ZERO);
                Assert.isTrue(applicable.compareTo(BigDecimal.ZERO) > 0, "该优惠券仅限指定商品使用");
            } else {
                // 全场券对“剩余应付”生效
                applicable = remainingPayable;
            }

            BigDecimal minSpend = c.getMinSpend() == null ? BigDecimal.ZERO : BigDecimal.valueOf(c.getMinSpend());
            Assert.isTrue(applicable.compareTo(minSpend) >= 0, "未满足优惠券使用门槛");

            BigDecimal discount = BigDecimal.ZERO;
            if (c.getType() != null && c.getType() == 1) {
                BigDecimal amount = c.getAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(c.getAmount());
                discount = amount.min(applicable);
            } else if (c.getType() != null && c.getType() == 2) {
                BigDecimal rate = c.getDiscount() == null ? BigDecimal.ONE : BigDecimal.valueOf(c.getDiscount());
                if (rate.compareTo(BigDecimal.ZERO) < 0) rate = BigDecimal.ZERO;
                if (rate.compareTo(BigDecimal.ONE) > 0) rate = BigDecimal.ONE;
                discount = applicable.multiply(BigDecimal.ONE.subtract(rate));
                discount = discount.setScale(2, java.math.RoundingMode.HALF_UP);
            }
            Assert.isTrue(discount.compareTo(BigDecimal.ZERO) > 0, "该优惠券无法产生优惠");

            if (discount.compareTo(remainingPayable) > 0) {
                discount = remainingPayable;
            }

            totalDiscount = totalDiscount.add(discount);
            remainingPayable = remainingPayable.subtract(discount);

            OrderCoupon oc = new OrderCoupon();
            oc.setOrderId(null); // 订单保存后再回填
            oc.setUserId(userId);
            oc.setCouponId(c.getCouponId());
            oc.setCouponName(c.getCouponName());
            oc.setType(c.getType());
            oc.setScopeType(c.getScopeType());
            oc.setProductId(c.getProductId());
            oc.setDiscountAmount(discount);
            oc.setStatus(0); // 锁定
            orderCouponsToInsert.add(oc);
        }

        actualAmount = totalAmount.subtract(totalDiscount);
        if (actualAmount.compareTo(BigDecimal.ZERO) < 0) actualAmount = BigDecimal.ZERO;

        // 查询收货地址信息
        Address address = addressService.getAddressById(userId, orderCreateDTO.getAddressId());
        Assert.notNull(address, "收货地址不存在");
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setActualAmount(actualAmount);
        order.setStatus(0); // 待付款
        order.setPaymentMethod(orderCreateDTO.getPaymentMethod());
        order.setShippingAddressId(orderCreateDTO.getAddressId());
        order.setConsignee(address.getConsignee());
        order.setConsigneePhone(address.getPhone());
        order.setConsigneeAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        // 兼容字段：优先记录“全场券”，否则记录第一张券
        Long mainCouponId = null;
        if (!couponsToApply.isEmpty()) {
            UserCoupon global = couponsToApply.stream()
                    .filter(c -> c.getScopeType() == null || c.getScopeType() == 0)
                    .findFirst()
                    .orElse(null);
            mainCouponId = global != null ? global.getCouponId() : couponsToApply.get(0).getCouponId();
        }
        order.setCouponId(mainCouponId);
        order.setRemark(orderCreateDTO.getRemark());
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());

        // 保存订单
        save(order);

        // 设置订单商品的订单ID并保存
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
        }
        orderItemMapper.batchInsert(orderItems);

        // 商品库存已在前面直接更新，无需额外同步

        // 锁定优惠券（支持多张）：下单后先锁券（避免重复使用），支付成功再核销
        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            int locked = userCouponMapper.lockByUserIdAndCouponId(userId, c.getCouponId(), order.getId(), now);
            Assert.isTrue(locked > 0, "优惠券锁定失败（可能已使用/已锁定/已过期）");
        }
        // 写入订单-优惠券记录（用于展示与追溯）
        for (com.yuanhaoran.entity.OrderCoupon oc : orderCouponsToInsert) {
            oc.setOrderId(order.getId());
            orderCouponMapper.insert(oc);
        }

        // 如果是从购物车创建的订单，删除购物车中的对应商品
        if (orderCreateDTO.getCartItemIds() != null && !orderCreateDTO.getCartItemIds().isEmpty()) {
            for (Long cartItemId : orderCreateDTO.getCartItemIds()) {
                cartService.deleteCartItem(userId, cartItemId);
            }
        }

        // 站内信：下单待支付通知（失败不影响主流程）
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setType(1);
            n.setTitle("订单待支付");
            n.setContent("您的订单 " + order.getOrderNo() + " 待支付，请在30分钟内完成支付，否则订单将自动取消。");
            n.setLinkType("order");
            n.setLinkId(order.getId());
            notificationService.sendNotification(n);
        } catch (Exception e) {
            log.warn("发送下单通知失败，orderId={}，原因={}", order.getId(), e.getMessage());
        }

        // 转换为VO返回
        return convertToOrderVO(order, orderItems);
    }

    @Override
    public OrderVO getOrderDetail(Long orderId, Long userId) {
        // 查询订单
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        // 验证用户权限
        Assert.isTrue(order.getUserId().equals(userId), "无权查看此订单");
        // 用户已软删除的订单不可查看
        Assert.isTrue(order.getUserDeleted() == null || order.getUserDeleted() != 1, "订单不存在");

        // 查询订单商品
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        // 若当前为待评价(3)但已全部评价，则自愈为已完成(4)，避免状态不一致
        fixOrderStatusIfAllReviewed(order, orderItems);

        // 转换为VO返回
        return convertToOrderVO(order, orderItems);
    }

    @Override
    public IPage<OrderVO> getOrderPage(Page<Order> page, Long userId, Integer status) {
        // 分页查询订单
        IPage<Order> orderPage = orderMapper.selectUserOrderPage(page, userId, status);

        // 转换为VO（含待评价→已完成的状态自愈）
        List<OrderVO> orderVOs = orderPage.getRecords().stream().map(order -> {
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
            fixOrderStatusIfAllReviewed(order, orderItems);
            return convertToOrderVO(order, orderItems);
        }).collect(Collectors.toList());

        // 构建分页结果
        IPage<OrderVO> resultPage = new Page<>();
        resultPage.setRecords(orderVOs);
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setSize(orderPage.getSize());
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setPages(orderPage.getPages());

        return resultPage;
    }

    @Override
    public IPage<OrderVO> getAdminOrderPage(Page<Order> page, Integer status, String keyword) {
        // 分页查询订单
        IPage<Order> orderPage = orderMapper.selectAdminPage(page, status, keyword);

        // 转换为VO
        List<OrderVO> orderVOs = orderPage.getRecords().stream().map(order -> {
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
            return convertToOrderVO(order, orderItems);
        }).collect(Collectors.toList());

        // 构建分页结果
        IPage<OrderVO> resultPage = new Page<>();
        resultPage.setRecords(orderVOs);
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setSize(orderPage.getSize());
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setPages(orderPage.getPages());

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        // 查询订单
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        // 验证用户权限
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        // 验证订单状态
        Assert.isTrue(order.getStatus() == 0, "只有待付款的订单可以取消");

        // 更新订单状态
        order.setStatus(5); // 已取消
        order.setUpdateTime(new Date());
        boolean result = updateById(order);

        // 释放锁定的优惠券（支持叠加：仅锁定券会被释放；已使用不回退）
        userCouponMapper.unlockByOrderAll(userId, orderId, LocalDateTime.now());
        orderCouponMapper.releaseLockedByOrderId(orderId);

        // 站内信：取消订单通知（失败不影响主流程）
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setType(1);
            n.setTitle("订单已取消");
            n.setContent("您的订单 " + order.getOrderNo() + " 已取消。");
            n.setLinkType("order");
            n.setLinkId(order.getId());
            notificationService.sendNotification(n);
        } catch (Exception e) {
            log.warn("发送取消订单通知失败，orderId={}，原因={}", orderId, e.getMessage());
        }

        // 释放规格库存
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        for (OrderItem orderItem : orderItems) {
            ProductSku productSku = productSkuMapper.selectById(orderItem.getProductSkuId());
            if (productSku != null) {
                // 释放库存
                productSku.setStock(productSku.getStock() + orderItem.getQuantity());
                productSkuMapper.updateById(productSku);
            }
        }

        return result;
    }

    @Override
    public int cancelExpiredUnpaidOrders(int timeoutMinutes) {
        // 超时阈值：订单创建时间早于 cutoff 且仍为待付款(status=0)
        long timeoutMillis = Math.max(1, timeoutMinutes) * 60L * 1000L;
        Date cutoff = new Date(System.currentTimeMillis() - timeoutMillis);

        List<Order> candidates = this.lambdaQuery()
                .eq(Order::getStatus, 0)
                .lt(Order::getCreateTime, cutoff)
                .list();

        if (candidates == null || candidates.isEmpty()) {
            return 0;
        }

        int cancelled = 0;
        for (Order order : candidates) {
            try {
                // 如果存在“已成功”的支付记录，则跳过（以免误取消）
                PaymentRecord pr = paymentRecordMapper.selectByOrderId(order.getId());
                if (pr != null) {
                    if (pr.getStatus() != null && pr.getStatus() == 1) {
                        continue;
                    }
                    // 若支付记录仍在，但支付记录创建时间未超时，则先跳过，降低并发误判风险
                    if (pr.getCreateTime() != null && pr.getCreateTime().after(cutoff)) {
                        continue;
                    }
                }

                // CAS式更新：只有仍为待付款才取消，避免和支付回调/用户操作冲突
                boolean updated = this.lambdaUpdate()
                        .eq(Order::getId, order.getId())
                        .eq(Order::getStatus, 0)
                        .set(Order::getStatus, 5) // 已取消
                        .set(Order::getUpdateTime, new Date())
                        .update();

                if (!updated) {
                    continue;
                }

                // 释放锁定优惠券（支持叠加）
                userCouponMapper.unlockByOrderAll(order.getUserId(), order.getId(), LocalDateTime.now());
                orderCouponMapper.releaseLockedByOrderId(order.getId());

                // 站内信：超时取消通知（失败不影响主流程）
                try {
                    Notification n = new Notification();
                    n.setUserId(order.getUserId());
                    n.setType(1);
                    n.setTitle("订单超时已取消");
                    n.setContent("您的订单 " + order.getOrderNo() + " 超过支付时限已自动取消。");
                    n.setLinkType("order");
                    n.setLinkId(order.getId());
                    notificationService.sendNotification(n);
                } catch (Exception e) {
                    log.warn("发送超时取消通知失败，orderId={}，原因={}", order.getId(), e.getMessage());
                }

                // 释放规格库存
                List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
                for (OrderItem orderItem : orderItems) {
                    ProductSku productSku = productSkuMapper.selectById(orderItem.getProductSkuId());
                    if (productSku != null) {
                        // 释放库存
                        productSku.setStock(productSku.getStock() + orderItem.getQuantity());
                        productSkuMapper.updateById(productSku);
                    }
                }

                cancelled++;
            } catch (Exception e) {
                log.warn("自动取消超时订单失败，orderId={}，原因={}", order.getId(), e.getMessage());
            }
        }

        return cancelled;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderCoupon(Long orderId, Long userId, Long couponId) {
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        Assert.isTrue(order.getStatus() == 0, "只有待付款订单才能修改优惠券");

        LocalDateTime now = LocalDateTime.now();

        // 若原订单有优惠券，且与新券不同：先释放旧锁（仅锁定券会被释放，已使用不回退）
        Long oldCouponId = order.getCouponId();
        if (oldCouponId != null && (couponId == null || !oldCouponId.equals(couponId))) {
            userCouponMapper.unlockByOrder(userId, oldCouponId, orderId, now);
        }

        // 取消优惠券
        if (couponId == null) {
            order.setCouponId(null);
            order.setActualAmount(order.getTotalAmount());
            order.setUpdateTime(new Date());
            return updateById(order);
        }

        // 查询订单商品，用于“指定商品券”计算
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);

        // 允许两种情况：
        // 1) 该券尚未使用（status=0）
        // 2) 该券已被本订单锁定（status=3 & order_id=orderId）
        com.yuanhaoran.entity.UserCoupon userCoupon = userCouponMapper.selectUnusedByUserIdAndCouponId(userId, couponId);
        boolean alreadyLockedByThisOrder = false;
        if (userCoupon == null) {
            userCoupon = userCouponMapper.selectLockedByUserIdAndCouponIdAndOrderId(userId, couponId, orderId);
            alreadyLockedByThisOrder = userCoupon != null;
        }
        Assert.notNull(userCoupon, "优惠券不可用（未领取/已使用/已被其他订单占用/不存在）");

        // 时间有效性
        Assert.isTrue(userCoupon.getExpireTime() != null && !now.isAfter(userCoupon.getExpireTime()), "优惠券已过期");
        Assert.isTrue(userCoupon.getStartTime() != null && !now.isBefore(userCoupon.getStartTime()), "优惠券未到可用时间");
        Assert.isTrue(userCoupon.getEndTime() != null && !now.isAfter(userCoupon.getEndTime()), "优惠券已结束");

        BigDecimal totalAmount = order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount();

        // 计算可作用金额：全场/指定商品
        BigDecimal applicableAmount = totalAmount;
        if (userCoupon.getScopeType() != null && userCoupon.getScopeType() == 1 && userCoupon.getProductId() != null) {
            applicableAmount = BigDecimal.ZERO;
            for (OrderItem oi : orderItems) {
                if (userCoupon.getProductId().equals(oi.getProductId())) {
                    BigDecimal line = oi.getPrice().multiply(new BigDecimal(oi.getQuantity()));
                    applicableAmount = applicableAmount.add(line);
                }
            }
            Assert.isTrue(applicableAmount.compareTo(BigDecimal.ZERO) > 0, "该优惠券仅限指定商品使用");
        }

        // 门槛校验（按可作用金额判断）
        BigDecimal minSpend = userCoupon.getMinSpend() == null ? BigDecimal.ZERO : BigDecimal.valueOf(userCoupon.getMinSpend());
        Assert.isTrue(applicableAmount.compareTo(minSpend) >= 0, "未满足优惠券使用门槛");

        // 计算优惠金额
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (userCoupon.getType() != null && userCoupon.getType() == 1) {
            BigDecimal amount = userCoupon.getAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(userCoupon.getAmount());
            discountAmount = amount.min(applicableAmount);
        } else if (userCoupon.getType() != null && userCoupon.getType() == 2) {
            BigDecimal rate = userCoupon.getDiscount() == null ? BigDecimal.ONE : BigDecimal.valueOf(userCoupon.getDiscount());
            if (rate.compareTo(BigDecimal.ZERO) < 0) rate = BigDecimal.ZERO;
            if (rate.compareTo(BigDecimal.ONE) > 0) rate = BigDecimal.ONE;
            discountAmount = applicableAmount.multiply(BigDecimal.ONE.subtract(rate));
            discountAmount = discountAmount.setScale(2, java.math.RoundingMode.HALF_UP);
        }
        Assert.isTrue(discountAmount.compareTo(BigDecimal.ZERO) > 0, "该优惠券无法产生优惠");

        if (discountAmount.compareTo(totalAmount) > 0) {
            discountAmount = totalAmount;
        }
        BigDecimal actualAmount = totalAmount.subtract(discountAmount);

        // 锁券（如果尚未被本订单锁定）
        if (!alreadyLockedByThisOrder) {
            int locked = userCouponMapper.lockByUserIdAndCouponId(userId, couponId, orderId, now);
            Assert.isTrue(locked > 0, "优惠券锁定失败（可能已使用/已锁定/已过期）");
        }

        // 更新订单金额与券
        order.setCouponId(couponId);
        order.setActualAmount(actualAmount);
        order.setUpdateTime(new Date());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderCoupons(Long orderId, Long userId, List<Long> couponIds) {
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        Assert.isTrue(order.getStatus() == 0, "只有待付款订单才能修改优惠券");

        LocalDateTime now = LocalDateTime.now();

        // 释放该订单当前锁定的所有用户券（不会回退已使用券）
        userCouponMapper.unlockByOrderAll(userId, orderId, now);
        // 释放订单券记录（仅锁定态）
        orderCouponMapper.releaseLockedByOrderId(orderId);

        // 取消所有优惠券
        if (couponIds == null || couponIds.isEmpty()) {
            order.setCouponId(null);
            order.setActualAmount(order.getTotalAmount());
            order.setUpdateTime(new Date());
            return updateById(order);
        }

        // 去重 + 最多2张
        LinkedHashSet<Long> set = new LinkedHashSet<>();
        for (Long cid : couponIds) if (cid != null) set.add(cid);
        Assert.isTrue(set.size() <= 2, "每单最多使用2张优惠券");

        // 查询订单商品
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        Map<Long, BigDecimal> productSubtotals = new HashMap<>();
        for (OrderItem oi : orderItems) {
            BigDecimal line = oi.getPrice().multiply(new BigDecimal(oi.getQuantity()));
            productSubtotals.merge(oi.getProductId(), line, BigDecimal::add);
        }

        BigDecimal totalAmount = order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount();

        // 拉取用户券实例：允许未使用(status=0)，不允许被其他订单锁定
        List<com.yuanhaoran.entity.UserCoupon> couponsToApply = new ArrayList<>();
        for (Long cid : set) {
            com.yuanhaoran.entity.UserCoupon uc = userCouponMapper.selectUnusedByUserIdAndCouponId(userId, cid);
            Assert.notNull(uc, "优惠券不可用（未领取/已使用/已被占用）");
            couponsToApply.add(uc);
        }

        boolean hasDiscountType = couponsToApply.stream().anyMatch(c -> c.getType() != null && c.getType() == 2);
        if (hasDiscountType) {
            Assert.isTrue(couponsToApply.size() == 1, "折扣券不能与其他优惠券叠加");
        } else if (couponsToApply.size() == 2) {
            long scopeGlobal = couponsToApply.stream().filter(c -> c.getScopeType() == null || c.getScopeType() == 0).count();
            long scopeProduct = couponsToApply.stream().filter(c -> c.getScopeType() != null && c.getScopeType() == 1).count();
            Assert.isTrue(scopeGlobal == 1 && scopeProduct == 1, "叠加仅支持：1张全场券 + 1张指定商品券");
        }

        // 时间窗校验
        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            Assert.isTrue(c.getExpireTime() != null && !now.isAfter(c.getExpireTime()), "优惠券已过期");
            Assert.isTrue(c.getStartTime() != null && !now.isBefore(c.getStartTime()), "优惠券未到可用时间");
            Assert.isTrue(c.getEndTime() != null && !now.isAfter(c.getEndTime()), "优惠券已结束");
        }

        // 固定顺序：先指定商品券，再全场券
        couponsToApply.sort((a, b) -> {
            int sa = (a.getScopeType() != null && a.getScopeType() == 1) ? 0 : 1;
            int sb = (b.getScopeType() != null && b.getScopeType() == 1) ? 0 : 1;
            return Integer.compare(sa, sb);
        });

        BigDecimal remainingPayable = totalAmount;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<com.yuanhaoran.entity.OrderCoupon> orderCouponsToInsert = new ArrayList<>();

        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            BigDecimal applicable = remainingPayable;
            if (c.getScopeType() != null && c.getScopeType() == 1 && c.getProductId() != null) {
                applicable = productSubtotals.getOrDefault(c.getProductId(), BigDecimal.ZERO);
                Assert.isTrue(applicable.compareTo(BigDecimal.ZERO) > 0, "该优惠券仅限指定商品使用");
            }

            BigDecimal minSpend = c.getMinSpend() == null ? BigDecimal.ZERO : BigDecimal.valueOf(c.getMinSpend());
            Assert.isTrue(applicable.compareTo(minSpend) >= 0, "未满足优惠券使用门槛");

            BigDecimal discount = BigDecimal.ZERO;
            if (c.getType() != null && c.getType() == 1) {
                BigDecimal amount = c.getAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(c.getAmount());
                discount = amount.min(applicable);
            } else if (c.getType() != null && c.getType() == 2) {
                BigDecimal rate = c.getDiscount() == null ? BigDecimal.ONE : BigDecimal.valueOf(c.getDiscount());
                if (rate.compareTo(BigDecimal.ZERO) < 0) rate = BigDecimal.ZERO;
                if (rate.compareTo(BigDecimal.ONE) > 0) rate = BigDecimal.ONE;
                discount = applicable.multiply(BigDecimal.ONE.subtract(rate));
                discount = discount.setScale(2, java.math.RoundingMode.HALF_UP);
            }
            Assert.isTrue(discount.compareTo(BigDecimal.ZERO) > 0, "该优惠券无法产生优惠");

            if (discount.compareTo(remainingPayable) > 0) discount = remainingPayable;
            remainingPayable = remainingPayable.subtract(discount);
            totalDiscount = totalDiscount.add(discount);

            OrderCoupon oc = new OrderCoupon();
            oc.setOrderId(orderId);
            oc.setUserId(userId);
            oc.setCouponId(c.getCouponId());
            oc.setCouponName(c.getCouponName());
            oc.setType(c.getType());
            oc.setScopeType(c.getScopeType());
            oc.setProductId(c.getProductId());
            oc.setDiscountAmount(discount);
            oc.setStatus(0);
            orderCouponsToInsert.add(oc);
        }

        // 锁券（全部）
        for (com.yuanhaoran.entity.UserCoupon c : couponsToApply) {
            int locked = userCouponMapper.lockByUserIdAndCouponId(userId, c.getCouponId(), orderId, now);
            Assert.isTrue(locked > 0, "优惠券锁定失败（可能已使用/已锁定/已过期）");
        }
        for (com.yuanhaoran.entity.OrderCoupon oc : orderCouponsToInsert) {
            orderCouponMapper.insert(oc);
        }

        BigDecimal actual = totalAmount.subtract(totalDiscount);
        if (actual.compareTo(BigDecimal.ZERO) < 0) actual = BigDecimal.ZERO;

        // 兼容字段：优先记录全场券
        Long mainCouponId = null;
        UserCoupon global = couponsToApply.stream()
                .filter(c -> c.getScopeType() == null || c.getScopeType() == 0)
                .findFirst()
                .orElse(null);
        mainCouponId = global != null ? global.getCouponId() : couponsToApply.get(0).getCouponId();

        order.setCouponId(mainCouponId);
        order.setActualAmount(actual);
        order.setUpdateTime(new Date());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceipt(Long orderId, Long userId) {
        // 查询订单
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        // 验证用户权限
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        // 验证订单状态
        Assert.isTrue(order.getStatus() == 2, "只有待收货的订单可以确认收货");

        // 更新订单状态
        order.setStatus(3); // 待评价
        order.setUpdateTime(new Date());
        boolean ok = updateById(order);

        if (ok) {
            try {
                Notification n = new Notification();
                n.setUserId(userId);
                n.setType(1);
                n.setTitle("确认收货成功");
                n.setContent("您的订单 " + order.getOrderNo() + " 已确认收货，请及时评价。");
                n.setLinkType("order");
                n.setLinkId(order.getId());
                notificationService.sendNotification(n);
            } catch (Exception e) {
                log.warn("发送确认收货通知失败，orderId={}，原因={}", orderId, e.getMessage());
            }
        }

        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(Long orderId, Long userId) {
        // 查询订单
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        // 验证用户权限
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        // 验证订单状态
        Assert.isTrue(order.getStatus() == 3, "只有待评价的订单可以完成");

        // 更新订单状态
        order.setStatus(4); // 已完成
        order.setUpdateTime(new Date());
        boolean ok = updateById(order);

        if (ok) {
            try {
                Notification n = new Notification();
                n.setUserId(userId);
                n.setType(1);
                n.setTitle("订单已完成");
                n.setContent("您的订单 " + order.getOrderNo() + " 已完成，感谢您的购买！");
                n.setLinkType("order");
                n.setLinkId(order.getId());
                notificationService.sendNotification(n);
            } catch (Exception e) {
                log.warn("发送订单完成通知失败，orderId={}，原因={}", orderId, e.getMessage());
            }
        }

        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long orderId, Integer status) {
        // 查询订单
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");

        // 更新订单状态
        order.setStatus(status);
        order.setUpdateTime(new Date());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean shipOrder(Long orderId, ShipOrderDTO dto) {
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getStatus() == 1 || order.getStatus() == 2, "只有待发货或待收货的订单可以发货");

        order.setStatus(2); // 待收货
        order.setLogisticsCompany(dto.getLogisticsCompany());
        order.setLogisticsNo(genLogisticsNoIfEmpty(dto.getLogisticsNo()));
        order.setExpressStation(dto.getExpressStation());
        order.setShipperName(dto.getShipperName());
        order.setShipperPhone(dto.getShipperPhone());
        order.setShipperAddress(dto.getShipperAddress());
        order.setUpdateTime(new Date());
        boolean ok = updateById(order);

        if (ok) {
            try {
                StringBuilder content = new StringBuilder("您的订单 ").append(order.getOrderNo()).append(" 已发货，快递公司：")
                    .append(dto.getLogisticsCompany()).append("，运单号：").append(order.getLogisticsNo());
                if (dto.getExpressStation() != null && !dto.getExpressStation().isEmpty()) {
                    content.append("，快递站：").append(dto.getExpressStation());
                }
                if (dto.getShipperName() != null && !dto.getShipperName().isEmpty()) {
                    content.append("，发货人：").append(dto.getShipperName());
                    if (dto.getShipperPhone() != null && !dto.getShipperPhone().isEmpty()) {
                        content.append(" ").append(dto.getShipperPhone());
                    }
                }
                content.append("。");
                Notification n = new Notification();
                n.setUserId(order.getUserId());
                n.setType(1);
                n.setTitle("订单已发货");
                n.setContent(content.toString());
                n.setLinkType("order");
                n.setLinkId(order.getId());
                notificationService.sendNotification(n);
            } catch (Exception e) {
                log.warn("发送发货通知失败，orderId={}，原因={}", orderId, e.getMessage());
            }
        }
        return ok;
    }

    @Override
    public Order getOrderByOrderNo(String orderNo, Long userId) {
        return orderMapper.selectByOrderNoAndUserId(orderNo, userId);
    }
    
    @Override
    public Order getOrderByOrderNo(String orderNo) {
        return orderMapper.selectByOrderNo(orderNo);
    }

    @Autowired
    private PaymentService paymentService;

    @Override
    public Object payOrder(Long orderId, Long userId) {
        // 验证订单是否存在且属于当前用户
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getUserId().equals(userId), "无权操作该订单");
        Assert.isTrue(order.getStatus() == 0, "订单状态错误，只有待付款订单可以支付");

        // 创建支付
        PaymentVO paymentVO = paymentService.createPayment(orderId, userId, order.getPaymentMethod());
        return paymentVO;
    }

    /**
     * 生成订单号
     * @return 订单号
     */
    private String generateOrderNo() {
        // 生成订单号，格式：年月日时分秒+6位随机数
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int) (Math.random() * 1000000));
        return timestamp + random;
    }

    /**
     * 运单号为空时按当前时间自动生成，格式：WD+yyyyMMddHHmmss+4位随机数
     */
    private String genLogisticsNoIfEmpty(String logisticsNo) {
        if (logisticsNo != null && !logisticsNo.trim().isEmpty()) {
            return logisticsNo.trim();
        }
        return "WD" + new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
            + String.format("%04d", (int) (Math.random() * 10000));
    }

    /**
     * 若订单为待评价(3)但该订单下评价条数已不少于订单项数，则更新为已完成(4)，并回写 order 对象状态，避免“已全部评价仍显示待评价”的不一致。
     */
    private void fixOrderStatusIfAllReviewed(Order order, List<OrderItem> orderItems) {
        if (order == null || order.getStatus() == null || order.getStatus() != 3) {
            return;
        }
        if (orderItems == null || orderItems.isEmpty()) {
            return;
        }
        long reviewCount = reviewMapper.selectCount(
                new QueryWrapper<Review>().eq("order_id", order.getId()));
        if (reviewCount >= orderItems.size()) {
            orderMapper.update(null, new UpdateWrapper<Order>()
                    .eq("id", order.getId())
                    .eq("status", 3)
                    .set("status", 4)
                    .set("update_time", new Date()));
            order.setStatus(4);
        }
    }

    /**
     * 将订单转换为VO
     * @param order 订单
     * @param orderItems 订单商品
     * @return 订单VO
     */
    private OrderVO convertToOrderVO(Order order, List<OrderItem> orderItems) {
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(order, orderVO);

        // 设置订单状态文本
        String statusText;
        switch (order.getStatus()) {
            case 0:
                statusText = "待付款";
                break;
            case 1:
                statusText = "待发货";
                break;
            case 2:
                statusText = "待收货";
                break;
            case 3:
                statusText = "待评价";
                break;
            case 4:
                statusText = "已完成";
                break;
            case 5:
                statusText = "已取消";
                break;
            default:
                statusText = "未知状态";
        }
        orderVO.setStatusText(statusText);

        // 转换订单商品为VO
        List<OrderVO.OrderItemVO> itemVOs = new ArrayList<>();
        if (orderItems != null && !orderItems.isEmpty()) {
            itemVOs = orderItems.stream().map(item -> {
                OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
                BeanUtils.copyProperties(item, itemVO);
                return itemVO;
            }).collect(Collectors.toList());
        }
        orderVO.setItems(itemVOs);

        // 设置订单使用的优惠券列表（购物车/详情页已选优惠券在订单详情中正确展示）
        List<OrderCoupon> orderCoupons = orderCouponMapper.selectByOrderId(order.getId());
        if (orderCoupons != null && !orderCoupons.isEmpty()) {
            List<OrderVO.CouponRecordVO> couponVOs = orderCoupons.stream().map(oc -> {
                OrderVO.CouponRecordVO vo = new OrderVO.CouponRecordVO();
                vo.setCouponId(oc.getCouponId());
                vo.setScopeType(oc.getScopeType());
                vo.setCouponName(oc.getCouponName());
                return vo;
            }).collect(Collectors.toList());
            orderVO.setCoupons(couponVOs);
        }

        // 设置用户名
        try {
            User user = userService.getById(order.getUserId());
            if (user != null) {
                orderVO.setUsername(user.getUsername());
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败: {}", e.getMessage());
        }

        return orderVO;
    }

    @Override
    public void markUserDeleted(Long orderId, Long userId) {
        Order order = getById(orderId);
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getUserId().equals(userId), "无权操作此订单");
        order.setUserDeleted(1);
        order.setUpdateTime(new Date());
        updateById(order);
    }

    @Override
    public boolean hasUnfinishedOrders(Long userId) {
        if (userId == null) {
            return false;
        }
        // 0=待付款 1=待发货 2=待收货；存在任一则视为未完成，不允许删除/注销用户
        long count = lambdaQuery()
                .eq(Order::getUserId, userId)
                .in(Order::getStatus, 0, 1, 2)
                .count();
        return count > 0;
    }

    @Override
    public List<OrderExportVO> exportOrders(Long userId, Integer status) {
        // 查询用户订单
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.eq("user_id", userId);
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");
        List<Order> orders = list(qw);
        return convertToExportVOs(orders);
    }

    @Override
    public List<OrderExportVO> exportAllOrders(Integer status, String keyword) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(w -> w.like("order_no", keyword).or().like("consignee", keyword));
        }
        qw.orderByDesc("create_time");
        List<Order> orders = list(qw);
        return convertToExportVOs(orders);
    }

    /**
     * 将订单列表转换为导出VO
     */
    private List<OrderExportVO> convertToExportVOs(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream().map(order -> {
            OrderExportVO vo = new OrderExportVO();
            vo.setOrderNo(order.getOrderNo());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setActualAmount(order.getActualAmount());
            vo.setStatusText(getStatusText(order.getStatus()));
            vo.setPaymentMethod(order.getPaymentMethod());
            vo.setPaymentTime(order.getPaymentTime());
            vo.setConsignee(order.getConsignee());
            vo.setConsigneePhone(order.getConsigneePhone());
            vo.setConsigneeAddress(order.getConsigneeAddress());
            vo.setLogisticsCompany(order.getLogisticsCompany());
            vo.setLogisticsNo(order.getLogisticsNo());
            vo.setRemark(order.getRemark());
            vo.setCreateTime(order.getCreateTime());

            // 获取用户名
            try {
                User user = userService.getById(order.getUserId());
                if (user != null) {
                    vo.setUsername(user.getUsername());
                }
            } catch (Exception e) {
                log.warn("获取用户名失败: {}", e.getMessage());
            }

            // 获取订单商品名称
            List<OrderItem> items = orderItemMapper.selectList(
                    new QueryWrapper<OrderItem>().eq("order_id", order.getId()));
            if (items != null && !items.isEmpty()) {
                String names = items.stream()
                        .map(item -> item.getProductName() + " x" + item.getQuantity())
                        .collect(Collectors.joining(", "));
                vo.setProductNames(names);
            }

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 订单状态数字转中文
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待付款";
            case 1: return "待发货";
            case 2: return "待收货";
            case 3: return "待评价";
            case 4: return "已完成";
            case 5: return "已取消";
            default: return "未知";
        }
    }

}