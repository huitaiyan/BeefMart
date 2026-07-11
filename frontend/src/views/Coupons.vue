<template>
  <div class="coupons-container">
    <h2>优惠券</h2>

    <div class="tabs">
      <button class="tab-btn" :class="{ active: activeTab === 'center' }" @click="activeTab = 'center'">领券中心</button>
      <button class="tab-btn" :class="{ active: activeTab === 'my' }" @click="activeTab = 'my'">我的优惠券</button>
    </div>

    <!-- 领券中心 -->
    <div v-if="activeTab === 'center'" class="coupons-list">
      <div class="coupon-item" v-for="coupon in availableCoupons" :key="coupon.id">
        <div class="coupon-value">
          <span class="coupon-amount">
            <template v-if="coupon.type === 1">¥{{ formatMoney(coupon.amount) }}</template>
            <template v-else>{{ formatDiscount(coupon.discount) }}折</template>
          </span>
          <span class="coupon-min">满{{ formatMoney(coupon.minSpend) }}可用</span>
        </div>
        <div class="coupon-info">
          <h4>{{ coupon.name }}</h4>
          <p class="coupon-desc">
            {{ getScopeText(coupon) }}
            <span v-if="coupon.validDays">，领取后{{ coupon.validDays }}天内有效</span>
          </p>
          <p class="coupon-expiry">活动截止：{{ formatTime(coupon.endTime) }}</p>
        </div>
        <div class="coupon-actions">
          <button
            class="btn receive-btn"
            :disabled="receivedCouponIds.has(coupon.id)"
            @click="handleReceive(coupon.id)"
          >
            {{ receivedCouponIds.has(coupon.id) ? '已领取' : '领取' }}
          </button>
        </div>
      </div>
      <div v-if="availableCoupons.length === 0" class="empty-coupons">
        <i class="el-icon-ticket"></i>
        <p>暂无可领取优惠券</p>
      </div>
    </div>

    <!-- 我的优惠券 -->
    <div v-else class="coupons-list">
      <div class="status-filters">
        <button class="filter-btn" :class="{ active: myStatus === 'all' }" @click="myStatus = 'all'">全部</button>
        <button class="filter-btn" :class="{ active: myStatus === 'unused' }" @click="myStatus = 'unused'">未使用</button>
        <button class="filter-btn" :class="{ active: myStatus === 'used' }" @click="myStatus = 'used'">已使用</button>
        <button class="filter-btn" :class="{ active: myStatus === 'expired' }" @click="myStatus = 'expired'">已过期</button>
      </div>

      <div class="coupon-item" v-for="uc in filteredMyCoupons" :key="uc.id">
        <div class="coupon-value">
          <span class="coupon-amount">
            <template v-if="uc.type === 1">¥{{ formatMoney(uc.amount) }}</template>
            <template v-else>{{ formatDiscount(uc.discount) }}折</template>
          </span>
          <span class="coupon-min">满{{ formatMoney(uc.minSpend) }}可用</span>
        </div>
        <div class="coupon-info">
          <h4>{{ uc.couponName }}</h4>
          <p class="coupon-desc">{{ getScopeText(uc) }}</p>
          <p class="coupon-expiry">有效期至：{{ formatTime(uc.expireTime) }}</p>
        </div>
        <div class="coupon-status" :class="{ expired: uc.status === 2, used: uc.status === 1 }">
          {{ getUserCouponStatusText(uc.status) }}
        </div>
      </div>

      <div v-if="filteredMyCoupons.length === 0" class="empty-coupons">
        <i class="el-icon-ticket"></i>
        <p>暂无优惠券</p>
      </div>
    </div>
  </div>
</template>

<script>
import { getAvailableCoupons, getUserCoupons, receiveCoupon } from '../api/coupon'
import { getProductDetail } from '../api/product'

export default {
  name: 'Coupons',
  data() {
    return {
      activeTab: 'center',
      myStatus: 'all',
      availableCoupons: [],
      myCoupons: [],
      receivedCouponIds: new Set(),
      productNameCache: {} // { [productId]: name }
    }
  },
  mounted() {
    this.refreshAll()
  },
  computed: {
    filteredMyCoupons() {
      const list = this.myCoupons || []
      if (this.myStatus === 'unused') return list.filter(c => c.status === 0 || c.status === 3)
      if (this.myStatus === 'used') return list.filter(c => c.status === 1)
      if (this.myStatus === 'expired') return list.filter(c => c.status === 2)
      return list
    }
  },
  methods: {
    async refreshAll() {
      await Promise.all([this.fetchAvailableCoupons(), this.fetchMyCoupons()])
      await this.fillProductNames()
    },

    async fetchAvailableCoupons() {
      try {
        this.availableCoupons = await getAvailableCoupons()
      } catch (e) {
        console.error('获取可领取优惠券失败:', e)
        this.availableCoupons = []
      }
    },

    async fetchMyCoupons() {
      try {
        this.myCoupons = await getUserCoupons()
        this.receivedCouponIds = new Set((this.myCoupons || []).map(c => c.couponId))
      } catch (e) {
        console.error('获取我的优惠券失败:', e)
        this.myCoupons = []
        this.receivedCouponIds = new Set()
      }
    },

    async fillProductNames() {
      const productIds = new Set()
      ;(this.availableCoupons || []).forEach(c => {
        if (c.scopeType === 1 && c.productId) productIds.add(c.productId)
      })
      ;(this.myCoupons || []).forEach(c => {
        if (c.scopeType === 1 && c.productId) productIds.add(c.productId)
      })

      for (const pid of productIds) {
        if (this.productNameCache[pid]) continue
        try {
          const p = await getProductDetail(pid)
          this.productNameCache[pid] = p?.name || `商品ID:${pid}`
        } catch (e) {
          this.productNameCache[pid] = `商品ID:${pid}`
        }
      }
    },

    getScopeText(coupon) {
      if (coupon.scopeType === 1 && coupon.productId) {
        const name = this.productNameCache[coupon.productId] || `商品ID:${coupon.productId}`
        return `仅限：${name}`
      }
      return '全场通用'
    },

    getUserCouponStatusText(status) {
      if (status === 0) return '未使用'
      if (status === 1) return '已使用'
      if (status === 2) return '已过期'
      if (status === 3) return '已锁定(待支付)'
      return status
    },

    formatMoney(v) {
      if (v === null || v === undefined) return '0.00'
      const n = Number(v)
      if (Number.isNaN(n)) return String(v)
      return n.toFixed(2)
    },

    formatDiscount(v) {
      const n = Number(v)
      if (Number.isNaN(n) || n <= 0) return '10.0'
      // 0.9 => 9.0 折
      return (n * 10).toFixed(1)
    },

    formatTime(v) {
      if (!v) return ''
      // 后端是 yyyy-MM-dd HH:mm:ss
      return String(v)
    },

    async handleReceive(couponId) {
      try {
        const ok = await receiveCoupon(couponId)
        if (ok) {
          this.$message.success('领取成功')
          await this.fetchMyCoupons()
        } else {
          this.$message.warning('领取失败（可能已领取/已过期/已领完）')
        }
      } catch (e) {
        console.error('领取优惠券失败:', e)
        this.$message.error('领取失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.coupons-container {
  padding: 20px 0;
}

.coupons-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.tab-btn {
  padding: 8px 14px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
}

.tab-btn.active {
  border-color: #e74c3c;
  color: #e74c3c;
}

.status-filters {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.filter-btn {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  font-size: 12px;
}

.filter-btn.active {
  border-color: #e74c3c;
  color: #e74c3c;
}

.coupons-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.coupon-item {
  display: flex;
  align-items: center;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.coupon-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background-color: #e74c3c;
}

.coupon-value {
  flex: 0 0 120px;
  text-align: center;
  margin-right: 20px;
}

.coupon-amount {
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.coupon-min {
  font-size: 12px;
  color: #666;
  display: block;
  margin-top: 5px;
}

.coupon-info {
  flex: 1;
}

.coupon-info h4 {
  margin-bottom: 5px;
  color: #333;
}

.coupon-desc {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.coupon-expiry {
  font-size: 12px;
  color: #999;
}

.coupon-status {
  flex: 0 0 80px;
  text-align: center;
  font-size: 14px;
  color: #e74c3c;
  font-weight: bold;
}

.coupon-status.expired {
  color: #999;
}

.coupon-status.used {
  color: #95a5a6;
}

.coupon-actions {
  flex: 0 0 90px;
  display: flex;
  justify-content: flex-end;
}

.receive-btn {
  padding: 8px 14px;
  border: 1px solid #e74c3c;
  border-radius: 6px;
  background: #e74c3c;
  color: #fff;
  cursor: pointer;
}

.receive-btn:disabled {
  background: #ccc;
  border-color: #ccc;
  cursor: not-allowed;
}

.empty-coupons {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-coupons i {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 15px;
}

.empty-coupons p {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .coupon-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .coupon-value {
    flex: none;
    margin-right: 0;
    text-align: left;
  }
  
  .coupon-status {
    flex: none;
    align-self: flex-end;
  }
}
</style>