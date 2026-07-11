<template>
  <div class="delete-account-container">
    <h2>账户注销</h2>
    <div class="delete-account-form">
      <div class="form-section">
        <h3>注销确认</h3>
        <p class="warning-message">
          注销账户将永久删除您的所有数据，包括订单、地址、优惠券等信息，此操作不可恢复。
        </p>
      </div>
      
      <div class="form-section">
        <h3>身份验证</h3>
        <div class="form-group">
          <label for="phone">手机号</label>
          <div class="phone-input">
            <input 
              type="tel" 
              id="phone" 
              v-model="deleteForm.phone" 
              placeholder="请输入您的手机号" 
              required
              readonly
            >
          </div>
        </div>
        
        <div class="form-group">
          <label for="verificationCode">验证码</label>
          <div class="code-input">
            <input 
              type="text" 
              id="verificationCode" 
              v-model="deleteForm.verificationCode" 
              placeholder="请输入验证码"
              maxlength="4" 
              required
            >
            <span class="displayed-code" @click="generateCode" title="点击刷新验证码">{{ displayedCode }}</span>
          </div>
        </div>
        
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="deleteForm.password" 
            placeholder="请输入您的密码" 
            required
          >
        </div>
      </div>
      
      <div class="form-section confirm-section">
        <div class="checkbox-group">
          <input 
            type="checkbox" 
            id="confirmDelete" 
            v-model="deleteForm.confirmDelete"
            required
          >
          <label for="confirmDelete">
            我已阅读并确认注销账户的后果，且确认要注销此账户
          </label>
        </div>
      </div>
      
      <div v-if="errorMessage" class="error-message">
        <i class="el-icon-error"></i>
        {{ errorMessage }}
      </div>
      
      <div v-if="successMessage" class="success-message">
        <i class="el-icon-success"></i>
        {{ successMessage }}
      </div>
      
      <div class="form-actions">
        <button 
          type="button" 
          class="btn cancel-btn" 
          @click="handleCancel" 
          :disabled="loading"
        >
          取消
        </button>
        <button 
          type="button" 
          class="btn delete-btn" 
          @click="handleDeleteAccount" 
          :disabled="!deleteForm.confirmDelete || loading"
        >
          <i v-if="loading" class="el-icon-loading el-icon--right"></i>
          {{ loading ? '处理中...' : '确认注销' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { getCurrentUser } from '../api/user'
import request from '../api/request'

export default {
  name: 'DeleteAccount',
  data() {
    return {
      deleteForm: {
        phone: '',
        verificationCode: '',
        password: '',
        confirmDelete: false
      },
      displayedCode: '',
      errorMessage: '',
      successMessage: '',
      loading: false
    }
  },
  mounted() {
    this.fetchUserInfo()
    // 页面加载时自动生成验证码
    this.generateCode()
  },
  methods: {
    async fetchUserInfo() {
      try {
        const userInfo = await getCurrentUser()
        if (userInfo.phone) {
          this.deleteForm.phone = userInfo.phone
        } else {
          this.errorMessage = '您的账户未绑定手机号，无法注销'
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.errorMessage = '获取用户信息失败，请重新登录'
      }
    },
    generateCode() {
      // 生成4位随机验证码（0-9、a-z、A-Z）
      const chars = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
      let code = ''
      for (let i = 0; i < 4; i++) {
        code += chars.charAt(Math.floor(Math.random() * chars.length))
      }
      this.displayedCode = code
      console.log('生成的验证码:', code)
    },
    async handleDeleteAccount() {
      // 表单验证
      if (!this.deleteForm.phone) {
        this.errorMessage = '请输入手机号'
        this.generateCode()
        return
      }

      if (!this.deleteForm.password) {
        this.errorMessage = '请输入密码'
        this.generateCode()
        return
      }
      if (!this.deleteForm.confirmDelete) {
        this.errorMessage = '请确认注销账户'
        this.generateCode()
        return
      }
      if (!this.deleteForm.verificationCode) {
        this.errorMessage = '请输入验证码'
        this.generateCode()
        return
      }
      if (this.deleteForm.verificationCode.length !== 4) {
        this.errorMessage = '验证码应为4位（0-9、a-z、A-Z）'
        this.generateCode()
        return
      }
      // 验证用户输入的验证码（不区分大小写）
      if (this.deleteForm.verificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
        this.errorMessage = '验证码错误，请重新输入'
        this.generateCode()
        this.deleteForm.verificationCode = ''
        return
      }
      try {
        this.errorMessage = ''
        this.successMessage = ''
        this.loading = true
        
        // 调用后端API注销账户
        const response = await request({
          url: '/auth/delete-account',
          method: 'post',
          data: this.deleteForm
        })
        
        if (response.message === '账户注销成功') {
          // 清除本地存储的登录信息
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          localStorage.removeItem('userId')
          localStorage.removeItem('userInfo')
          localStorage.removeItem('role')
          // 显示成功消息
          this.successMessage = '账户注销成功，正在跳转...'
          // 跳转到登录页
          setTimeout(() => {
            this.$router.push('/login')
          }, 2000)
        } else {
          throw new Error(response.message || '注销账户失败')
        }
      } catch (error) {
        console.error('注销账户失败:', error)
        // 优先使用后端返回的 message，避免显示 "Request failed with status code 400"
        let errorMessage = '注销账户失败，请稍后重试'
        if (error.response && error.response.data) {
          const data = error.response.data
          if (typeof data === 'object' && data.message) {
            errorMessage = data.message
          } else if (typeof data === 'string') {
            errorMessage = data
          }
        } else if (error.message && !error.message.includes('status code')) {
          errorMessage = error.message
        }
        
        const errorMap = {
          '手机号与用户绑定的手机号不一致': '您输入的手机号与账号绑定的手机号不一致',
          '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
          '密码错误': '您输入的密码不正确，请重新输入',
          '用户不存在': '用户不存在，请重新登录',
          '手机号不能为空': '请输入手机号',
          '验证码不能为空': '请输入验证码',
          '密码不能为空': '请输入密码',
          '存在未支付、待发货或待收货的订单，无法注销，请先完成或取消相关订单': '存在未支付、待发货或待收货的订单，无法注销，请先完成或取消相关订单'
        }
        this.errorMessage = errorMap[errorMessage] || errorMessage
        this.successMessage = ''
        this.generateCode()
      } finally {
        this.loading = false
      }
    },
    handleCancel() {
      this.$router.go(-1)
    }
  }
}
</script>

<style scoped>
.delete-account-container {
  padding: 20px 0;
}

.delete-account-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.delete-account-form {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.form-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.form-section h3 {
  font-size: 16px;
  margin-bottom: 15px;
  color: #333;
}

.warning-message {
  color: #e74c3c;
  font-weight: bold;
  line-height: 1.5;
  margin-bottom: 10px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #e74c3c;
  box-shadow: 0 0 0 2px rgba(231, 76, 60, 0.1);
}

.phone-input {
  display: flex;
  align-items: center;
}

.code-input {
  display: flex;
  gap: 10px;
  align-items: center;
}

.code-input input {
  flex: 1;
}

.displayed-code {
  display: inline-block;
  padding: 12px 20px;
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
  letter-spacing: 4px;
  cursor: pointer;
  user-select: none;
  background-color: #f8f9fa;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  transition: all 0.3s;
  min-width: 120px;
  text-align: center;
}

.displayed-code:hover {
  background-color: #e74c3c;
  color: #fff;
}

.checkbox-group {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.checkbox-group input {
  margin-top: 2px;
  width: auto;
}

.checkbox-group label {
  flex: 1;
  margin-bottom: 0;
  line-height: 1.5;
  color: #666;
}

.error-message {
  background-color: #fef0f0;
  color: #e74c3c;
  padding: 12px 16px;
  border-radius: 4px;
  margin-bottom: 20px;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-left: 4px solid #e74c3c;
  animation: fadeIn 0.3s ease-in-out;
}

.success-message {
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 12px 16px;
  border-radius: 4px;
  margin-bottom: 20px;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-left: 4px solid #67c23a;
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 120px;
}

.cancel-btn {
  background-color: #fff;
  color: #333;
  border: 1px solid #ddd;
}

.cancel-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.delete-btn {
  background-color: #e74c3c;
  color: #fff;
}

.delete-btn:hover:not(:disabled) {
  background-color: #c0392b;
}

.delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .delete-account-form {
    padding: 15px;
  }
  
  .code-input {
    flex-direction: column;
    align-items: stretch;
  }
  
  .send-code {
    width: 100%;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>