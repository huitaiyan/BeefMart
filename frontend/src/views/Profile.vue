<template>
  <div class="profile-container">
    <h2>个人中心</h2>
    
    <!-- 用户信息卡片 -->
    <div class="user-info-card">
      <div class="user-avatar">
        <img
          :src="userInfo.avatar || defaultAvatar"
          alt="用户头像"
          loading="lazy"
        >
      </div>
      <div class="user-details">
        <h3>{{ userInfo.username || userInfo.name || '未命名用户' }}</h3>
        <p class="user-role-text">
          {{ userInfo.roleName || roleNameFromCode(userInfo.role) }}
        </p>
        <p class="user-phone" v-if="userInfo.phone">{{ userInfo.phone }}</p>
        <p class="user-email" v-if="userInfo.email">{{ userInfo.email }}</p>
        <button class="btn edit-info-btn" @click="handleEditInfo">编辑个人信息</button>
      </div>
    </div>
    
    <!-- 订单状态概览 -->
    <div class="order-overview">
      <h3>我的订单</h3>
      <div class="order-stats">
        <div class="order-stat-item">
          <router-link to="/orders?pending">
            <i class="el-icon-time"></i>
            <span>待付款</span>
            <span class="order-count">{{ orderStats.pending }}</span>
          </router-link>
        </div>
        <div class="order-stat-item">
          <router-link to="/orders?paid">
            <i class="el-icon-loading"></i>
            <span>待发货</span>
            <span class="order-count">{{ orderStats.paid }}</span>
          </router-link>
        </div>
        <div class="order-stat-item">
          <router-link to="/orders?shipped">
            <i class="el-icon-truck"></i>
            <span>待收货</span>
            <span class="order-count">{{ orderStats.shipped }}</span>
          </router-link>
        </div>
        <div class="order-stat-item">
          <router-link to="/orders?toReview">
            <i class="el-icon-star-on"></i>
            <span>待评价</span>
            <span class="order-count">{{ orderStats.toReview }}</span>
          </router-link>
        </div>
      </div>
    </div>
    
    <!-- 快捷功能 -->
    <div class="quick-functions">
      <h3>快捷功能</h3>
      <div class="function-grid">
        <div class="function-item">
          <router-link to="/addresses">
            <i class="el-icon-location"></i>
            <span>地址管理</span>
          </router-link>
        </div>
        <div class="function-item">
          <router-link to="/coupons">
            <i class="el-icon-ticket"></i>
            <span>我的优惠券</span>
          </router-link>
        </div>
        <div class="function-item">
          <router-link to="/favorites">
            <i class="el-icon-star-off"></i>
            <span>我的收藏</span>
          </router-link>
        </div>
        <div class="function-item">
          <router-link to="/history">
            <i class="el-icon-time"></i>
            <span>浏览历史</span>
          </router-link>
        </div>
        <div class="function-item">
          <router-link to="/reviews">
            <i class="el-icon-message"></i>
            <span>我的评价</span>
          </router-link>
        </div>
        <div class="function-item">
          <router-link to="/settings">
            <i class="el-icon-setting"></i>
            <span>账户设置</span>
          </router-link>
        </div>
      </div>
    </div>
    
    <!-- 安全设置 -->
    <div class="security-settings">
      <h3>安全设置</h3>
      <div class="security-items">
        <div class="security-item">
          <span class="security-label">修改密码</span>
          <button class="btn security-btn" @click="handleChangePassword">修改</button>
        </div>
        <div class="security-item">
          <span class="security-label">绑定手机</span>
          <span class="security-status">{{ userInfo.phone ? '已绑定' : '未绑定' }}</span>
          <button class="btn security-btn" @click="handleBindPhone">{{ userInfo.phone ? '更换' : '绑定' }}</button>
        </div>
        <div class="security-item">
          <span class="security-label">绑定邮箱</span>
          <span class="security-status">{{ userInfo.email ? '已绑定' : '未绑定' }}</span>
          <button class="btn security-btn" @click="handleBindEmail">{{ userInfo.email ? '更换' : '绑定' }}</button>
        </div>
      </div>
    </div>
    
    <!-- 退出登录 -->
    <div class="logout-section">
      <button class="btn logout-btn" @click="handleLogout">退出登录</button>
    </div>
  </div>
</template>

<script>
import { getCurrentUser } from '../api/user'
import { getOrderList } from '../api/order'
import { checkCanReview } from '../api/review'

export default {
  name: 'Profile',
  data() {
    return {
      userInfo: {
        username: '',
        phone: '',
        email: '',
        avatar: ''
      },
      orderStats: {
        pending: 0,
        paid: 0,
        shipped: 0,
        toReview: 0
      },
      defaultAvatar: 'https://via.placeholder.com/100'
    }
  },
  mounted() {
    this.fetchUserInfo()
    this.fetchOrderStats()
  },
  methods: {
    normalizeOrderStatus(order) {
      const raw = order?.status
      if (raw === null || raw === undefined) return raw

      const num = Number(raw)
      if (!Number.isNaN(num)) return num

      const str = String(raw).trim()
      const enMap = {
        pending: 0,
        paid: 1,
        shipped: 2,
        toReview: 3,
        completed: 4,
        cancelled: 5
      }
      if (str in enMap) return enMap[str]

      const zh = (str || order?.statusText || '').trim()
      const zhMap = {
        待付款: 0,
        待发货: 1,
        待收货: 2,
        待评价: 3,
        已完成: 4,
        已取消: 5
      }
      return zhMap[zh] ?? raw
    },

    async fetchUserInfo() {
      try {
        const response = await getCurrentUser()
        this.userInfo = response
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },
    roleNameFromCode(role) {
      const r = Number(role)
      if (r === 1) return '管理员'
      if (r === 2) return '商家'
      return '普通用户'
    },

    async fetchOrderStats() {
      try {
        const result = await getOrderList(1, 1000, null)

        if (result === '未认证') {
          localStorage.removeItem('token')
          this.$message?.error?.('登录状态已失效，请重新登录')
          this.$router.push('/login')
          return
        }

        let orders = []
        if (result && typeof result === 'object' && Array.isArray(result.records)) {
          orders = result.records
        } else if (Array.isArray(result)) {
          orders = result
        }

        orders = orders.map(o => ({
          ...o,
          status: this.normalizeOrderStatus(o),
          items: o.items || []
        }))

        const stats = { pending: 0, paid: 0, shipped: 0, toReview: 0 }

        // 先统计三个状态（不需要额外请求）
        orders.forEach(o => {
          if (o.status === 0) stats.pending++
          if (o.status === 1) stats.paid++
          if (o.status === 2) stats.shipped++
        })

        // 待评价：只统计“确实还有未评价商品”的订单
        const toReviewOrders = orders.filter(o => o.status === 3 && Array.isArray(o.items) && o.items.length > 0)
        for (const order of toReviewOrders) {
          let hasUnreviewed = false
          for (const item of order.items) {
            try {
              const canReview = await checkCanReview(order.id, item.id)
              if (canReview) {
                hasUnreviewed = true
              }
            } catch (e) {
              // 出错时保守处理：认为可评价，避免漏掉
              hasUnreviewed = true
            }
            if (hasUnreviewed) break
          }
          if (hasUnreviewed) stats.toReview++
        }

        this.orderStats = stats
      } catch (error) {
        console.error('获取订单统计失败:', error)
      }
    },
    handleLogout() {
      if (confirm('确定要退出登录吗？')) {
        // 清除本地存储的登录信息（与登录流程保持一致）
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('userInfo')
        localStorage.removeItem('role')
        // 跳转到登录页
        this.$router.push('/login')
      }
    },
    handleEditInfo() {
      this.$router.push('/edit-profile');
    },
    handleChangePassword() {
      this.$router.push('/change-password');
    },
    handleBindPhone() {
      const action = this.userInfo.phone ? 'change' : 'bind';
      this.$router.push(`/bind-phone?action=${action}`);
    },
    handleBindEmail() {
      const action = this.userInfo.email ? 'change' : 'bind';
      this.$router.push(`/bind-email?action=${action}`);
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px 0;
}

.profile-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.profile-container h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #333;
}

/* 用户信息卡片 */
.user-info-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  align-items: center;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.user-avatar {
  width: 100px;
  height: 100px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  display: block;
}

.user-details h3 {
  margin-bottom: 5px;
  color: #333;
}

.user-details {
  flex: 1;
  padding-left: 20px;
}

.user-role-text {
  font-size: 14px;
  color: #666;
  margin-bottom: 6px;
}

.user-phone {
  color: #666;
  margin-bottom: 15px;
}

.edit-info-btn {
  padding: 8px 16px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #fff;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.3s;
}

.edit-info-btn:hover {
  background-color: #e74c3c;
  color: #fff;
}

/* 订单状态概览 */
.order-overview {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.order-stats {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
}

.order-stat-item {
  flex: 1;
  min-width: 120px;
  text-align: center;
  padding: 15px;
  border-radius: 8px;
  transition: all 0.3s;
}

.order-stat-item:hover {
  background-color: #f9f9f9;
}

.order-stat-item a {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  color: #333;
}

.order-stat-item i {
  font-size: 24px;
  margin-bottom: 10px;
  color: #e74c3c;
}

.order-stat-item span {
  font-size: 14px;
}

.order-count {
  margin-top: 5px;
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
}

/* 快捷功能 */
.quick-functions {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 15px;
}

.function-item {
  text-align: center;
  padding: 20px 10px;
  border-radius: 8px;
  transition: all 0.3s;
}

.function-item:hover {
  background-color: #f9f9f9;
}

.function-item a {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  color: #333;
}

.function-item i {
  font-size: 24px;
  margin-bottom: 10px;
  color: #e74c3c;
}

.function-item span {
  font-size: 14px;
}

/* 安全设置 */
.security-settings {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

.security-label {
  font-size: 14px;
  color: #333;
}

.security-status {
  font-size: 14px;
  color: #666;
  margin-right: 10px;
}

.security-btn {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 12px;
}

.security-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

/* 退出登录 */
.logout-section {
  text-align: center;
  margin-top: 30px;
}

.logout-btn {
  padding: 10px 30px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #fff;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.3s;
}

.logout-btn:hover {
  background-color: #e74c3c;
  color: #fff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-info-card {
    flex-direction: column;
    text-align: center;
  }

  .user-avatar {
    margin-right: 0;
    margin-bottom: 15px;
  }

  .order-stats {
    flex-direction: column;
  }

  .order-stat-item {
    min-width: 100%;
    margin-bottom: 10px;
  }

  .function-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .security-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .security-status {
    margin-right: 0;
  }
}
</style>