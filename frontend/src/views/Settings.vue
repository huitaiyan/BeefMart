<template>
  <div class="settings-container">
    <h2>账户设置</h2>
    <div class="settings-list">
      <div class="settings-section">
        <h3>个人信息</h3>
        <div class="settings-item">
          <span class="settings-label">头像</span>
          <div class="settings-value">
            <img :src="userInfo.avatar || 'https://via.placeholder.com/50'" alt="用户头像" class="settings-avatar">
            <span class="settings-action" @click="handleEditAvatar">修改</span>
          </div>
        </div>
        <div class="settings-item">
          <span class="settings-label">用户名</span>
          <div class="settings-value">
            <span>{{ userInfo.username }}</span>
            <span class="settings-action" @click="handleEditUsername">修改</span>
          </div>
        </div>
      </div>
      
      <div class="settings-section">
        <h3>安全设置</h3>
        <div class="settings-item">
          <span class="settings-label">修改密码</span>
          <span class="settings-action" @click="handleChangePassword">修改</span>
        </div>
        <div class="settings-item">
          <span class="settings-label">绑定手机</span>
          <div class="settings-value">
            <span>{{ userInfo.phone || '未绑定' }}</span>
            <span class="settings-action" @click="handleBindPhone">{{ userInfo.phone ? '更换' : '绑定' }}</span>
          </div>
        </div>
        <div class="settings-item">
          <span class="settings-label">绑定邮箱</span>
          <div class="settings-value">
            <span>{{ userInfo.email || '未绑定' }}</span>
            <span class="settings-action" @click="handleBindEmail">{{ userInfo.email ? '更换' : '绑定' }}</span>
          </div>
        </div>
      </div>
      

      
      <div class="settings-section danger-zone">
        <h3>危险操作</h3>
        <div class="settings-item settings-item-delete">
          <div class="settings-delete-left">
            <span class="settings-label danger">注销账户（删除账户）</span>
            <p class="settings-desc">永久删除本账户及所有数据（订单、地址、优惠券等），不可恢复。需验证手机号、验证码与登录密码；若有未支付、待发货或待收货订单，需先完成或取消后再注销。</p>
          </div>
          <span class="settings-action danger" @click="handleDeleteAccount">去注销</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getCurrentUser } from '../api/user'

export default {
  name: 'Settings',
  data() {
    return {
      userInfo: {
        username: '',
        phone: '',
        email: '',
        avatar: ''
      }
    }
  },
  mounted() {
    this.fetchUserInfo()
  },
  methods: {
    async fetchUserInfo() {
      try {
        const user = await getCurrentUser()
        this.userInfo = user
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },
    handleEditAvatar() {
      this.$router.push('/edit-profile')
    },
    handleEditUsername() {
      this.$router.push('/edit-profile')
    },
    handleChangePassword() {
      this.$router.push('/change-password')
    },
    handleBindPhone() {
      const action = this.userInfo.phone ? 'change' : 'bind'
      this.$router.push(`/bind-phone?action=${action}`)
    },
    handleBindEmail() {
      const action = this.userInfo.email ? 'change' : 'bind'
      this.$router.push(`/bind-email?action=${action}`)
    },
    handleDeleteAccount() {
      this.$router.push('/delete-account')
    }
  }
}
</script>

<style scoped>
.settings-container {
  padding: 20px 0;
}

.settings-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.settings-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.settings-section {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.settings-section h3 {
  font-size: 16px;
  color: #333;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  margin: 0;
}

.settings-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.settings-item-delete {
  align-items: flex-start;
}

.settings-delete-left {
  flex: 1;
  min-width: 0;
}

.settings-desc {
  font-size: 12px;
  color: #666;
  margin: 6px 0 0;
  line-height: 1.5;
}

.settings-item:last-child {
  border-bottom: none;
}

.settings-label {
  font-size: 14px;
  color: #333;
}

.settings-value {
  display: flex;
  align-items: center;
  gap: 10px;
}

.settings-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
}

.settings-action {
  font-size: 12px;
  color: #e74c3c;
  cursor: pointer;
}

.settings-action:hover {
  text-decoration: underline;
}

.danger-zone {
  border: 1px solid #fadbd8;
}

.danger-zone h3 {
  background-color: #fef5e7;
  border-bottom-color: #fadbd8;
}

.settings-label.danger {
  color: #e74c3c;
}

.settings-action.danger {
  color: #e74c3c;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .settings-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .settings-value {
    width: 100%;
    justify-content: space-between;
  }
}
</style>