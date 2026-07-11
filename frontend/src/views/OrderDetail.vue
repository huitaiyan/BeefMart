<template>
  <div class="order-detail-container">
    <h2>订单详情</h2>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    
    <!-- 错误状态 -->
    <div v-else-if="error" class="error">
      <el-icon><Warning /></el-icon>
      <span>{{ error }}</span>
      <el-button type="primary" @click="fetchOrderDetail(orderId)">重试</el-button>
    </div>
    
    <!-- 订单内容 -->
    <div v-else>
      <!-- 订单状态 -->
      <div class="order-status-section">
        <div class="status-card" :class="`status-${orderStatusMap[order.status]}`">
          <div class="status-icon">
            <i class="el-icon-success" v-if="order.status === 4"></i>
            <i class="el-icon-time" v-else-if="order.status === 0 || order.status === 1 || order.status === 2 || order.status === 3"></i>
            <i class="el-icon-close" v-else-if="order.status === 5"></i>
          </div>
          <div class="status-info">
            <h3>{{ getStatusText(order.status) }}</h3>
            <p v-if="order.status === 0">请在30分钟内完成支付，否则订单将自动取消</p>
            <p v-else-if="order.status === 1">商家正在处理您的订单，请耐心等待</p>
            <p v-else-if="order.status === 2">商品已发货，请注意查收</p>
            <p v-else-if="order.status === 3">请对商品进行评价</p>
            <p v-else-if="order.status === 4">订单已完成，感谢您的购买</p>
            <p v-else-if="order.status === 5">订单已取消</p>
          </div>
        </div>
      </div>
      
      <!-- 收货地址 -->
      <div class="address-section">
        <div class="section-header">
          <h3>收货信息</h3>
          <button v-if="order.status === 0" class="change-address-btn" @click="showAddressDialog = true">
            <i class="el-icon-edit"></i> 选择/新增地址
          </button>
        </div>
        <div class="address-card">
          <div class="address-icon">
            <i class="el-icon-location"></i>
          </div>
          <div class="address-info">
            <div class="recipient-info">
              <span class="recipient-name">{{ order.consignee }}</span>
              <span class="recipient-phone">{{ order.consigneePhone }}</span>
            </div>
            <div class="address-detail">
              {{ order.consigneeAddress }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 地址选择和新增弹窗 -->
      <el-dialog
        v-model="showAddressDialog"
        title="选择/新增收货地址"
        width="600px"
      >
        <!-- 地址列表 -->
        <div class="address-dialog-content">
          <div class="address-list">
            <div 
              class="address-item"
              v-for="address in addressList"
              :key="address.id"
              :class="{ 'selected': selectedAddressId === address.id }"
              @click="selectAddress(address)"
            >
              <div class="address-item-content">
                <div class="address-header">
                  <span class="address-name">{{ address.consignee }}</span>
                  <span class="address-phone">{{ address.phone }}</span>
                  <span v-if="address.isDefault === 1" class="default-tag">默认</span>
                </div>
                <div class="address-detail-text">
                  {{ address.province }} {{ address.city }} {{ address.district }} {{ address.detailAddress }}
                </div>
              </div>
              <div class="address-actions">
                <button class="select-btn" @click.stop="selectAddress(address)">选择</button>
              </div>
            </div>
            
            <!-- 新增地址表单 -->
            <div class="add-address-form">
              <h4>新增收货地址</h4>
              <el-form :model="newAddress" label-width="80px">
                <el-form-item label="收货人">
                  <el-input v-model="newAddress.consignee" placeholder="请输入收货人姓名"></el-input>
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="newAddress.phone" placeholder="请输入手机号"></el-input>
                </el-form-item>
                <el-form-item label="省份">
                  <el-input v-model="newAddress.province" placeholder="请输入省份"></el-input>
                </el-form-item>
                <el-form-item label="城市">
                  <el-input v-model="newAddress.city" placeholder="请输入城市"></el-input>
                </el-form-item>
                <el-form-item label="区县">
                  <el-input v-model="newAddress.district" placeholder="请输入区县"></el-input>
                </el-form-item>
                <el-form-item label="详细地址">
                  <el-input type="textarea" v-model="newAddress.detailAddress" placeholder="请输入详细地址"></el-input>
                </el-form-item>
                <el-form-item>
                  <el-checkbox v-model="newAddress.isDefault">设为默认地址</el-checkbox>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="addNewAddress">保存地址</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </div>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showAddressDialog = false">取消</el-button>
            <el-button type="primary" @click="confirmAddressChange" :disabled="selectedAddressId === null">确定</el-button>
          </span>
        </template>
      </el-dialog>
      
      <!-- 商品信息 -->
      <div class="products-section">
        <h3>商品信息</h3>
        <div class="products-list">
          <div class="product-item" v-for="product in order.items" :key="product.productId">
            <img :src="product.image" :alt="product.productName">
            <div class="product-info">
              <h4>{{ product.productName }}</h4>
              <p class="product-price">¥{{ product.price }}</p>
              <div v-if="order.status === 3" class="product-actions">
                <button 
                  v-if="!product.isReviewed"
                  class="btn-sm review-item-btn"
                  @click="handleReviewItem(product)"
                >
                  评价
                </button>
                <span v-else class="reviewed-tag">已评价</span>
              </div>
            </div>
            <div class="product-quantity">
              x{{ product.quantity }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 物流信息 -->
      <div class="logistics-section" v-if="order.status === 2 || order.status === 3">
        <h3>物流信息</h3>
        <div class="logistics-card">
          <div class="logistics-company">
            <span>快递公司：{{ order.logisticsCompany || '暂无' }}</span>
            <span>运单号：{{ order.logisticsNo || '暂无' }}</span>
          </div>
          <div class="logistics-status">
            <div class="logistics-item">
              <div class="logistics-time">{{ order.updateTime }}</div>
              <div class="logistics-content">{{ order.status === 2 ? '商品已发货，请注意查收' : '订单已完成' }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 订单信息 -->
      <div class="order-info-section">
        <h3>订单信息</h3>
        <div class="order-info-card">
          <div class="info-item">
            <span class="info-label">订单编号：</span>
            <span class="info-value">{{ order.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">下单时间：</span>
            <span class="info-value">{{ order.createTime }}</span>
          </div>
          <div class="info-item" v-if="order.paymentTime">
            <span class="info-label">支付时间：</span>
            <span class="info-value">{{ order.paymentTime }}</span>
          </div>
          <div class="info-item" v-if="order.status >= 2">
            <span class="info-label">发货时间：</span>
            <span class="info-value">{{ order.updateTime }}</span>
          </div>
          <div class="info-item" v-if="order.status === 3">
            <span class="info-label">完成时间：</span>
            <span class="info-value">{{ order.updateTime }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">支付方式：</span>
            <span class="info-value">{{ order.paymentMethod || '支付宝' }}</span>
          </div>
        </div>
      </div>
      
      <!-- 价格信息 -->
      <div class="price-section">
        <h3>价格信息</h3>
        <div class="price-card">
          <div class="price-item">
            <span class="price-label">商品总价：</span>
            <span class="price-value">¥{{ order.totalAmount }}</span>
          </div>
          <div class="price-item" v-if="usedCouponNames">
            <span class="price-label">{{ order.status === 0 ? '已选优惠券：' : '已使用优惠券：' }}</span>
            <span class="price-value">{{ usedCouponNames }}</span>
          </div>
          <div class="price-item" v-if="order.status === 0">
            <span class="price-label">优惠券：</span>
            <span class="price-value">
              <div class="coupon-selectors">
                <select v-model="selectedProductCouponId" @change="handleCouponChange" class="coupon-select">
                  <option value="">不使用商品券</option>
                  <option v-for="c in usableProductCoupons" :key="c.id" :value="String(c.couponId)">
                    {{ formatUserCouponOption(c) }}
                  </option>
                </select>
                <select v-model="selectedGlobalCouponId" @change="handleCouponChange" class="coupon-select">
                  <option value="">不使用全场券</option>
                  <option v-for="c in usableGlobalCoupons" :key="c.id" :value="String(c.couponId)">
                    {{ formatUserCouponOption(c) }}
                  </option>
                </select>
              </div>
              <div class="coupon-hint" v-if="couponHint">{{ couponHint }}</div>
            </span>
          </div>
          <div class="price-item" v-if="displayCouponDiscount > 0">
            <span class="price-label">优惠金额：</span>
            <span class="price-value">-¥{{ displayCouponDiscount.toFixed(2) }}</span>
          </div>
          <div class="price-item">
            <span class="price-label">运费：</span>
            <span class="price-value">¥0</span>
          </div>
          <div class="price-item total-price">
            <span class="price-label">实付款：</span>
            <span class="price-value">¥{{ actualPayment.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-section">
        <div class="action-buttons">
          <button 
            v-if="order.status === 0" 
            class="btn action-btn pay-btn"
            @click="handlePay"
          >
            立即支付
          </button>
          <button 
            v-if="order.status === 0" 
            class="btn action-btn cancel-btn"
            @click="handleCancel"
          >
            取消订单
          </button>
          <button 
            v-if="order.status === 2" 
            class="btn action-btn confirm-btn"
            @click="handleConfirm"
          >
            确认收货
          </button>
          <button 
            v-if="order.status === 3" 
            class="btn action-btn review-btn"
            @click="handleReview"
            :disabled="order.items && order.items.every(item => item.isReviewed)"
          >
            {{ order.items && order.items.every(item => item.isReviewed) ? '已评价' : '评价' }}
          </button>
          <button 
            class="btn action-btn back-btn"
            @click="goBack"
          >
            返回订单列表
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getOrderDetail, cancelOrder, payOrder, confirmReceipt, updateOrderAddress, updateOrderCoupon, updateOrderCoupons } from '../api/order'
import { checkCanReview } from '../api/review'
import { getAddressList, addAddress } from '../api/address'
import { getUserCoupons } from '../api/coupon'
import { Loading, Warning } from '@element-plus/icons-vue'

export default {
  name: 'OrderDetail',
  components: {
    Loading,
    Warning
  },
  data() {
    return {
      order: {
        id: 0,
        orderNo: '',
        createTime: '',
        updateTime: '',
        status: 0,
        totalAmount: 0,
        actualAmount: 0,
        paymentMethod: '',
        paymentTime: '',
        consignee: '',
        consigneePhone: '',
        consigneeAddress: '',
        logisticsCompany: '',
        logisticsNo: '',
        items: [],
        couponId: null
      },
      orderStatusMap: {
        0: 'pending',
        1: 'paid',
        2: 'shipped',
        3: 'toReview',
        4: 'completed',
        5: 'cancelled'
      },
      loading: false,
      error: '',
      orderId: 0,
      // 地址相关数据
      showAddressDialog: false,
      addressList: [],
      selectedAddressId: null,
      newAddress: {
        consignee: '',
        phone: '',
        province: '',
        city: '',
        district: '',
        detailAddress: '',
        isDefault: 0
      },
      // 优惠券相关
      myCoupons: [],
      usableGlobalCoupons: [],
      usableProductCoupons: [],
      selectedGlobalCouponId: '',
      selectedProductCouponId: '',
      couponHint: ''
    }
  },
  computed: {
    couponDiscount() {
      // 根据用户当前选择的优惠券计算优惠金额
      const total = Number(this.order.totalAmount || 0)
      let discount = 0
      
      // 优先从订单的 coupons 中获取已选优惠券的折扣金额（如果订单已有优惠券记录）
      const orderCoupons = this.order.coupons || []
      if (orderCoupons.length > 0 && this.order.status === 0) {
        // 待付款订单：如果用户当前选择与订单记录一致，使用订单记录的折扣
        // 否则使用用户新选择的优惠券计算
        const hasMatchingSelection = orderCoupons.some(oc => {
          const matchesProduct = oc.scopeType === 1 && String(oc.couponId) === String(this.selectedProductCouponId)
          const matchesGlobal = (oc.scopeType === 0 || oc.scopeType == null) && String(oc.couponId) === String(this.selectedGlobalCouponId)
          return matchesProduct || matchesGlobal
        })
        
        if (hasMatchingSelection) {
          // 如果选择未变，尝试从订单记录中获取折扣（但 OrderVO.CouponRecordVO 没有 discountAmount）
          // 所以还是从 usableCoupons 中查找
        }
      }
      
      // 计算商品券优惠
      if (this.selectedProductCouponId) {
        let productCoupon = this.usableProductCoupons.find(c => String(c.couponId) === String(this.selectedProductCouponId))
        // 如果在可用列表中找不到，尝试从订单的 coupons 中查找（用于已锁定但未在可用列表中的券）
        if (!productCoupon && orderCoupons.length > 0) {
          const orderCoupon = orderCoupons.find(oc => oc.scopeType === 1 && String(oc.couponId) === String(this.selectedProductCouponId))
          if (orderCoupon) {
            // 从 myCoupons 中查找对应的优惠券信息来计算折扣
            const myCoupon = (this.myCoupons || []).find(uc => String(uc.couponId) === String(orderCoupon.couponId))
            if (myCoupon && myCoupon.productId) {
              // 商品券按指定商品的小计计算
              const items = this.order.items || []
              let productSubtotal = 0
              items.forEach(it => {
                if (Number(it.productId) === Number(myCoupon.productId)) {
                  productSubtotal += Number(it.price) * Number(it.quantity)
                }
              })
              const minSpend = Number(myCoupon.minSpend || 0)
              if (productSubtotal >= minSpend) {
                let couponDiscount = 0
                if (myCoupon.type === 1) {
                  couponDiscount = Math.min(Number(myCoupon.amount || 0), productSubtotal)
                } else if (myCoupon.type === 2) {
                  const rate = Math.max(0, Math.min(1, Number(myCoupon.discount || 1)))
                  couponDiscount = productSubtotal * (1 - rate)
                  couponDiscount = Math.round(couponDiscount * 100) / 100
                }
                discount += Math.min(couponDiscount, total)
              }
            }
          }
        } else if (productCoupon) {
          discount += Number(productCoupon.discountAmount || 0)
        }
      }
      
      // 计算全场券优惠
      if (this.selectedGlobalCouponId) {
        let globalCoupon = this.usableGlobalCoupons.find(c => String(c.couponId) === String(this.selectedGlobalCouponId))
        // 如果在可用列表中找不到，尝试从订单的 coupons 中查找
        if (!globalCoupon && orderCoupons.length > 0) {
          const orderCoupon = orderCoupons.find(oc => (oc.scopeType === 0 || oc.scopeType == null) && String(oc.couponId) === String(this.selectedGlobalCouponId))
          if (orderCoupon) {
            // 从 myCoupons 中查找对应的优惠券信息来计算折扣
            const myCoupon = (this.myCoupons || []).find(uc => String(uc.couponId) === String(orderCoupon.couponId))
            if (myCoupon) {
              const applicable = total
              const minSpend = Number(myCoupon.minSpend || 0)
              if (applicable >= minSpend) {
                let couponDiscount = 0
                if (myCoupon.type === 1) {
                  couponDiscount = Math.min(Number(myCoupon.amount || 0), applicable)
                } else if (myCoupon.type === 2) {
                  const rate = Math.max(0, Math.min(1, Number(myCoupon.discount || 1)))
                  couponDiscount = applicable * (1 - rate)
                  couponDiscount = Math.round(couponDiscount * 100) / 100
                }
                discount += Math.min(couponDiscount, total)
              }
            }
          }
        } else if (globalCoupon) {
          discount += Number(globalCoupon.discountAmount || 0)
        }
      }
      
      // 优惠金额不能超过商品总价
      return Math.min(discount, total)
    },
    actualPayment() {
      const total = Number(this.order.totalAmount || 0)
      const discount = this.couponDiscount
      return total - discount
    },
    // 用于展示的优惠金额：待付款用当前选择，其他状态用订单记录的差额
    displayCouponDiscount() {
      if (this.order.status === 0) return this.couponDiscount
      const coupons = this.order.coupons || []
      if (coupons.length === 0) return 0
      const total = Number(this.order.totalAmount || 0)
      const actual = Number(this.order.actualAmount ?? this.order.totalAmount ?? 0)
      return Math.max(0, total - actual)
    },
    // 已选/已使用优惠券名称（用于价格区展示）
    usedCouponNames() {
      const list = this.order.coupons || []
      return list.map(c => c.couponName || '优惠券').filter(Boolean).join('、') || ''
    }
  },
  methods: {
    async fetchMyCoupons() {
      try {
        this.myCoupons = await getUserCoupons()
      } catch (e) {
        console.error('获取优惠券失败:', e)
        this.myCoupons = []
      } finally {
        this.refreshUsableCoupons()
      }
    },

    refreshUsableCoupons() {
      const now = new Date()
      const total = Number(this.order.totalAmount || 0)
      const items = this.order.items || []

      const productSubtotals = {}
      items.forEach(it => {
        const pid = it.productId
        const sub = Number(it.price) * Number(it.quantity)
        productSubtotals[pid] = (productSubtotals[pid] || 0) + sub
      })

      // 获取订单中已使用的优惠券ID列表（用于确保这些券显示在下拉框中）
      const orderCouponIds = new Set((this.order.coupons || []).map(c => String(c.couponId)))
      
      // 首先获取所有优惠券，包括已使用的和已锁定的
      const allCoupons = (this.myCoupons || [])
        .filter(uc => {
          // 包含：未使用的、已使用的（当前订单）、或当前订单已锁定的（orderId匹配且status=0）
          const isUnused = uc.status === 0 && (!uc.orderId || Number(uc.orderId) === Number(this.order.id))
          const isUsedByThisOrder = uc.status === 1 && Number(uc.orderId) === Number(this.order.id)
          const isInOrderCoupons = orderCouponIds.has(String(uc.couponId))
          return isUnused || isUsedByThisOrder || isInOrderCoupons
        })
        .filter(uc => {
          const expire = uc.expireTime ? new Date(uc.expireTime) : null
          if (expire && now > expire) return false
          const st = uc.startTime ? new Date(uc.startTime) : null
          const et = uc.endTime ? new Date(uc.endTime) : null
          if (st && now < st) return false
          if (et && now > et) return false
          return true
        })

      // 计算每个优惠券的适用金额和折扣金额
      const list = allCoupons.map(uc => {
        const scopeType = uc.scopeType ?? 0
        const productId = uc.productId
        const minSpend = Number(uc.minSpend || 0)
        const isInOrderCoupons = orderCouponIds.has(String(uc.couponId))

        let applicable = total
        if (scopeType === 1 && productId) {
          applicable = Number(productSubtotals[productId] || 0)
        }

        // 如果优惠券在订单中已使用，即使不满足当前门槛也认为可用（用于显示）
        const meets = isInOrderCoupons || (applicable >= minSpend && applicable > 0)
        let discountAmount = 0
        if (meets) {
          if (uc.type === 1) {
            discountAmount = Math.min(Number(uc.amount || 0), applicable)
          } else if (uc.type === 2) {
            const rate = Math.max(0, Math.min(1, Number(uc.discount || 1)))
            discountAmount = applicable * (1 - rate)
            discountAmount = Math.round(discountAmount * 100) / 100
          }
          discountAmount = Math.min(discountAmount, total)
        }

        return { ...uc, meets, discountAmount }
      })

      // 对于已使用的优惠券（状态为1）或可用的优惠券，保留在列表中
      // 特别地：如果优惠券在订单的 coupons 中，即使不满足门槛也要显示
      const usableList = list.filter(uc => {
        const isUsed = uc.status === 1
        const isUsable = uc.meets && uc.discountAmount > 0
        const isInOrderCoupons = orderCouponIds.has(String(uc.couponId))
        return isUsed || isUsable || isInOrderCoupons
      })

      // 显示选择的优惠券名称
      const selectedProductCoupon = usableList.find(c => String(c.couponId) === String(this.selectedProductCouponId))
      const selectedGlobalCoupon = usableList.find(c => String(c.couponId) === String(this.selectedGlobalCouponId))
      
      // 重置提示信息
      this.couponHint = ''
      
      // 显示选择的优惠券名称
      if (selectedProductCoupon && selectedGlobalCoupon) {
        const productCouponName = selectedProductCoupon.couponName || '商品券'
        const globalCouponName = selectedGlobalCoupon.couponName || '全场券'
        this.couponHint = `已选择：${productCouponName} + ${globalCouponName}`
      } else if (selectedProductCoupon) {
        const productCouponName = selectedProductCoupon.couponName || '商品券'
        this.couponHint = `已选择：${productCouponName}`
      } else if (selectedGlobalCoupon) {
        const globalCouponName = selectedGlobalCoupon.couponName || '全场券'
        this.couponHint = `已选择：${globalCouponName}`
      } else {
        this.couponHint = ''
      }
      
      this.usableProductCoupons = usableList.filter(c => c.scopeType === 1).sort((a, b) => (b.discountAmount || 0) - (a.discountAmount || 0))
      this.usableGlobalCoupons = usableList.filter(c => c.scopeType === 0 || c.scopeType === null || c.scopeType === undefined).sort((a, b) => (b.discountAmount || 0) - (a.discountAmount || 0))

      // 不重置用户当前选择的优惠券，确保下拉菜单正确显示所选优惠券
      // 只有当优惠券已过期或不可用时才考虑重置
      // 注释掉重置逻辑，确保用户选择的优惠券不会被重置
      /*
      if (this.selectedProductCouponId && !this.usableProductCoupons.some(c => String(c.couponId) === String(this.selectedProductCouponId))) {
        // 检查是否是当前订单使用的优惠券
        const isCurrentOrderCoupon = this.myCoupons.some(c => String(c.couponId) === String(this.selectedProductCouponId) && c.status === 1 && Number(c.orderId) === Number(this.order.id))
        if (!isCurrentOrderCoupon) {
          this.selectedProductCouponId = ''
        }
      }
      if (this.selectedGlobalCouponId && !this.usableGlobalCoupons.some(c => String(c.couponId) === String(this.selectedGlobalCouponId))) {
        // 检查是否是当前订单使用的优惠券
        const isCurrentOrderCoupon = this.myCoupons.some(c => String(c.couponId) === String(this.selectedGlobalCouponId) && c.status === 1 && Number(c.orderId) === Number(this.order.id))
        if (!isCurrentOrderCoupon) {
          this.selectedGlobalCouponId = ''
        }
      }
      */
    },

    formatUserCouponOption(uc) {
      const minSpend = Number(uc.minSpend || 0).toFixed(0)
      const off = Number(uc.discountAmount || 0).toFixed(2)
      const name = uc.couponName || '优惠券'
      return `${name}（满${minSpend}减¥${off}）`
    },

    async handleCouponChange() {
      if (this.order.status !== 0) return
      try {
        const couponIds = []
        if (this.selectedProductCouponId) couponIds.push(Number(this.selectedProductCouponId))
        if (this.selectedGlobalCouponId) couponIds.push(Number(this.selectedGlobalCouponId))

        // 保存当前选择的优惠券ID，用于后续恢复
        const currentSelectedProductCouponId = this.selectedProductCouponId
        const currentSelectedGlobalCouponId = this.selectedGlobalCouponId

        if (couponIds.length === 0) {
          await updateOrderCoupon(this.order.id, null)
        } else if (couponIds.length === 1) {
          await updateOrderCoupon(this.order.id, couponIds[0])
        } else {
          await updateOrderCoupons(this.order.id, couponIds)
        }
        
        // 直接刷新优惠券列表和提示信息，而不是重新获取订单详情
        // 这样可以避免订单详情中的优惠券信息覆盖用户的选择
        this.$nextTick(() => {
          // 恢复之前选择的优惠券ID，确保选择状态不会丢失
          this.selectedProductCouponId = currentSelectedProductCouponId
          this.selectedGlobalCouponId = currentSelectedGlobalCouponId
          this.refreshUsableCoupons()
        })
        this.$message.success('优惠券已更新')
      } catch (e) {
        console.error('更新优惠券失败:', e)
        this.$message.error(e?.response?.data || '更新优惠券失败，请稍后重试')
        // 回滚选择到订单当前券
        this.selectedGlobalCouponId = this.order.couponId ? String(this.order.couponId) : ''
        this.selectedProductCouponId = ''
        // 回滚后更新提示信息
        this.refreshUsableCoupons()
      }
    },
    getStatusText(status) {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '待评价',
        4: '已完成',
        5: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    // 获取地址列表
    async fetchAddresses() {
      try {
        const addresses = await getAddressList();
        this.addressList = addresses;
      } catch (error) {
        console.error('获取地址列表失败:', error);
        this.$message.error('获取地址列表失败，请稍后重试');
      }
    },
    // 选择地址
    selectAddress(address) {
      this.selectedAddressId = address.id;
    },
    // 新增地址（接口使用 AddressDTO：name、detail、isDefault 等）
    async addNewAddress() {
      try {
        // 验证表单
        if (!this.newAddress.consignee || !this.newAddress.phone || !this.newAddress.province || !this.newAddress.city || !this.newAddress.district || !this.newAddress.detailAddress) {
          this.$message.error('请填写完整的地址信息');
          return;
        }
        // 组装为 AddressDTO 字段：name(收货人)、detail(详细地址)、isDefault 为 0 或 1
        const dto = {
          name: this.newAddress.consignee,
          phone: this.newAddress.phone,
          province: this.newAddress.province,
          city: this.newAddress.city,
          district: this.newAddress.district,
          detail: this.newAddress.detailAddress,
          isDefault: this.newAddress.isDefault ? 1 : 0
        };
        const result = await addAddress(dto);
        if (result) {
          this.$message.success('地址添加成功');
          this.fetchAddresses();
          this.newAddress = {
            consignee: '',
            phone: '',
            province: '',
            city: '',
            district: '',
            detailAddress: '',
            isDefault: 0
          };
        } else {
          this.$message.error('地址添加失败，请稍后重试');
        }
      } catch (error) {
        console.error('添加地址失败:', error);
        this.$message.error(error?.response?.data?.message || '添加地址失败，请稍后重试');
      }
    },
    // 确认地址变更
    async confirmAddressChange() {
      try {
        if (!this.selectedAddressId) {
          this.$message.error('请选择地址');
          return;
        }
        
        // 查找选中的地址
        const selectedAddr = this.addressList.find(addr => addr.id === this.selectedAddressId);
        if (!selectedAddr) {
          this.$message.error('地址不存在');
          return;
        }
        
        // 更新订单地址
        await updateOrderAddress(this.order.id, selectedAddr.id);
        
        // 刷新订单详情
        await this.fetchOrderDetail(this.orderId);
        this.$message.success('地址更新成功');
        this.showAddressDialog = false;
      } catch (error) {
        console.error('更新地址失败:', error);
        this.$message.error('更新地址失败，请稍后重试');
      }
    },
    async handlePay() {
      try {
        const result = await payOrder(this.order.id);
        if (result.paymentUrl) {
          // 创建一个新窗口打开支付链接
          const payWindow = window.open('', '_blank');
          payWindow.document.write(result.paymentUrl);
          payWindow.document.close();
          
          // 窗口关闭后刷新订单详情
          payWindow.onbeforeunload = () => {
            // 窗口关闭后刷新订单详情
            this.fetchOrderDetail(this.order.id);
          };
        }
      } catch (error) {
        console.error('支付失败:', error);
        this.$message.error('支付失败，请稍后重试');
      }
    },
    async handleCancel() {
      if (confirm('确定要取消该订单吗？')) {
        try {
          await cancelOrder(this.order.id);
          this.$message.success('订单已取消');
          this.fetchOrderDetail(this.order.id);
        } catch (error) {
          console.error('取消订单失败:', error);
          this.$message.error('取消订单失败，请稍后重试');
        }
      }
    },
    async handleConfirm() {
      if (confirm('确定已收到商品吗？')) {
        try {
          await confirmReceipt(this.order.id);
          this.$message.success('确认收货成功');
          this.fetchOrderDetail(this.order.id);
        } catch (error) {
          console.error('确认收货失败:', error);
          this.$message.error('确认收货失败，请稍后重试');
        }
      }
    },
    handleReview() {
      // 跳转到评价页面，传递订单ID，显示所有商品
      this.$router.push({
        path: '/review',
        query: {
          orderId: this.order.id
        }
      });
    },
    handleReviewItem(product) {
      // 跳转到单个商品的评价页面
      this.$router.push({
        path: '/review',
        query: {
          orderId: this.order.id,
          orderItemId: product.id,
          productId: product.productId
        }
      });
    },
    goBack() {
      this.$router.push('/orders');
    },
    async fetchOrderDetail(orderId) {
      this.loading = true;
      this.error = '';
      
      try {
        const raw = await getOrderDetail(orderId);
        // 兼容接口被包装为 { data } / { body } 的情况，始终取到真正的订单对象
        const orderObj = (raw && typeof raw === 'object')
          ? (raw.data ?? raw.body ?? raw)
          : null;
        if (orderObj && typeof orderObj === 'object' && orderObj !== null) {
          // 为每个订单项添加isReviewed字段
          if (orderObj.items && orderObj.items.length > 0) {
            for (const item of orderObj.items) {
              try {
                const canReview = await checkCanReview(orderObj.id, item.id);
                item.isReviewed = !canReview;
              } catch (error) {
                console.error('检查评价状态失败:', error);
                item.isReviewed = false;
              }
            }
          }
          this.order = orderObj;
          if (orderObj.status === 0) {
            await this.fetchMyCoupons();
            this.$nextTick(() => {
              // 从订单优惠券回填「购物车/详情页已选」到下拉框
              const coupons = orderObj.coupons || [];
              if (coupons.length > 0) {
                coupons.forEach(coupon => {
                  if (coupon.scopeType === 1) {
                    this.selectedProductCouponId = String(coupon.couponId);
                  } else if (coupon.scopeType === 0 || coupon.scopeType == null) {
                    this.selectedGlobalCouponId = String(coupon.couponId);
                  }
                });
              } else if (orderObj.couponId) {
                this.selectedGlobalCouponId = String(orderObj.couponId);
              }
              this.refreshUsableCoupons();
            });
          } else {
            this.selectedProductCouponId = '';
            this.selectedGlobalCouponId = '';
            this.refreshUsableCoupons();
          }
        } else {
          throw new Error('获取订单详情失败，返回数据格式错误');
        }
      } catch (error) {
        console.error('获取订单详情失败:', error);
        this.error = error.message || '获取订单详情失败，请稍后重试';
        this.$message.error('获取订单详情失败，请稍后重试');
      } finally {
        this.loading = false;
      }
    }
  },
  watch: {
    // 当地址选择弹窗打开时，获取地址列表
    showAddressDialog(newVal) {
      if (newVal) {
        this.fetchAddresses();
      }
    }
  },
  mounted() {
    this.orderId = this.$route.params.id;
    if (this.orderId) {
      this.fetchOrderDetail(this.orderId);
    }
  }
}
</script>

<style scoped>
.order-detail-container {
  padding: 20px 0;
}

.order-detail-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

/* 加载和错误状态 */
.loading, .error {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  gap: 10px;
}

.loading {
  color: #409eff;
}

.error {
  color: #f56c6c;
}

.error .el-button {
  margin-left: 10px;
}

.order-detail-container h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #333;
}

/* 订单状态 */
.order-status-section {
  margin-bottom: 30px;
}

.status-card {
  display: flex;
  align-items: center;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.status-icon {
  font-size: 32px;
  margin-right: 20px;
}

.status-info h3 {
  font-size: 18px;
  margin-bottom: 5px;
  color: #333;
}

.status-info p {
  font-size: 14px;
  color: #666;
}

.status-pending .status-icon {
  color: #f39c12;
}

.status-paid .status-icon {
  color: #3498db;
}

.status-shipped .status-icon {
  color: #9b59b6;
}

.status-completed .status-icon {
  color: #27ae60;
}

.status-cancelled .status-icon {
  color: #95a5a6;
}

/* 收货地址 */
.address-section {
  margin-bottom: 30px;
}

.address-card {
  display: flex;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.address-icon {
  font-size: 24px;
  color: #e74c3c;
  margin-right: 20px;
}

.address-info {
  flex: 1;
}

.recipient-info {
  margin-bottom: 10px;
}

.recipient-name {
  font-size: 16px;
  font-weight: bold;
  margin-right: 20px;
  color: #333;
}

.recipient-phone {
  font-size: 14px;
  color: #666;
}

.address-detail {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 商品信息 */
.products-section {
  margin-bottom: 30px;
}

.products-list {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.product-item:last-child {
  border-bottom: none;
}

.product-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.product-info {
  flex: 1;
}

.product-info h4 {
  font-size: 14px;
  margin-bottom: 8px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  color: #333;
}

.product-price {
  font-size: 14px;
  color: #666;
}

.product-quantity {
  font-size: 14px;
  color: #666;
}

.product-actions {
  margin-top: 10px;
}

.review-item-btn {
  padding: 6px 12px;
  background-color: #3498db;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: background-color 0.3s;
}

.review-item-btn:hover {
  background-color: #2980b9;
}

.reviewed-tag {
  font-size: 12px;
  color: #95a5a6;
  background-color: #f0f0f0;
  padding: 4px 8px;
  border-radius: 12px;
}

/* 物流信息 */
.logistics-section {
  margin-bottom: 30px;
}

.logistics-card {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logistics-company {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  color: #666;
}

.logistics-company span {
  margin-right: 20px;
}

.logistics-item {
  margin-bottom: 15px;
  padding-left: 20px;
  position: relative;
}

.logistics-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 5px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #e74c3c;
}

.logistics-item:not(:last-child)::after {
  content: '';
  position: absolute;
  left: 3px;
  top: 13px;
  width: 2px;
  height: calc(100% + 10px);
  background-color: #f0f0f0;
}

.logistics-time {
  font-size: 12px;
  color: #95a5a6;
  margin-bottom: 5px;
}

.logistics-content {
  font-size: 14px;
  color: #666;
}

/* 订单信息 */
.order-info-section {
  margin-bottom: 30px;
}

.order-info-card {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
}

/* 价格信息 */
.price-section {
  margin-bottom: 30px;
}

.price-card {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.price-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
}

.price-item:last-child {
  margin-bottom: 0;
}

.price-label {
  color: #666;
}

.price-value {
  color: #333;
}

.coupon-select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
}

.coupon-selectors {
  display: flex;
  gap: 8px;
}

.coupon-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #999;
}

.total-price {
  font-weight: bold;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  margin-top: 10px;
}

.total-price .price-value {
  font-size: 18px;
  color: #e74c3c;
}

/* 操作按钮 */
.action-section {
  margin-top: 30px;
  border-top: 1px solid #f0f0f0;
  padding-top: 20px;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.action-btn {
  padding: 10px 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.pay-btn {
  background-color: #e74c3c;
  color: #fff;
  border-color: #e74c3c;
}

.pay-btn:hover {
  background-color: #c0392b;
}

.cancel-btn {
  border-color: #95a5a6;
  color: #95a5a6;
}

.cancel-btn:hover {
  background-color: #95a5a6;
  color: #fff;
}

.confirm-btn {
  border-color: #27ae60;
  color: #27ae60;
}

.confirm-btn:hover {
  background-color: #27ae60;
  color: #fff;
}

.review-btn {
  border-color: #3498db;
  color: #3498db;
}

.review-btn:hover {
  background-color: #3498db;
  color: #fff;
}

.back-btn {
  border-color: #95a5a6;
  color: #95a5a6;
}

.back-btn:hover {
  background-color: #95a5a6;
  color: #fff;
}

/* 地址选择弹窗样式 */
.address-dialog-content {
  max-height: 500px;
  overflow-y: auto;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.address-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 15px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-item:hover {
  border-color: #e74c3c;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.address-item.selected {
  border-color: #e74c3c;
  background-color: rgba(231, 76, 60, 0.05);
}

.address-item-content {
  flex: 1;
}

.address-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.address-name {
  font-weight: bold;
  margin-right: 15px;
  color: #333;
}

.address-phone {
  color: #666;
  margin-right: 15px;
}

.default-tag {
  background-color: #e74c3c;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.address-detail-text {
  color: #666;
  line-height: 1.5;
}

.address-actions {
  display: flex;
  align-items: flex-start;
}

.select-btn {
  padding: 6px 12px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: background-color 0.3s;
}

.select-btn:hover {
  background-color: #c0392b;
}

.add-address-form {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.add-address-form h4 {
  margin-bottom: 15px;
  color: #333;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.change-address-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  background-color: #fff;
  color: #e74c3c;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.change-address-btn:hover {
  background-color: #e74c3c;
  color: #fff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .status-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .status-icon {
    margin-bottom: 10px;
  }

  .address-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .address-icon {
    margin-bottom: 10px;
  }

  .product-item {
    flex-direction: column;
    align-items: flex-start;
    text-align: left;
  }

  .product-item img {
    margin-bottom: 10px;
  }

  .action-buttons {
    flex-wrap: wrap;
  }

  .action-btn {
    flex: 1;
    min-width: 120px;
  }

  .address-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .address-actions {
    align-self: flex-end;
  }
}
</style>