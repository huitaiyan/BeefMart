<template>
  <div class="bind-email-container">
    <h2>{{ isBinding ? '绑定邮箱' : '更换邮箱' }}</h2>
    <div class="bind-email-form">
      <form @submit.prevent="handleSubmit">
        <!-- 手机号 -->
        <div class="form-group">
          <label for="phone">手机号</label>
          <input 
            type="text" 
            id="phone" 
            v-model="formData.phone" 
            placeholder="请输入手机号"
            required
          >
        </div>
        
        <!-- 手机验证码 -->
        <div class="form-group">
          <label for="phoneVerificationCode">手机验证码</label>
          <div class="code-input">
            <input 
              type="text" 
              id="phoneVerificationCode" 
              v-model="formData.phoneVerificationCode"
              maxlength="4"
              placeholder="请输入验证码"
              required
            >
            <span class="displayed-code" @click="generateCode" title="点击刷新验证码">{{ displayedCode }}</span>
          </div>
        </div>
        
        <!-- 邮箱 -->
        <div class="form-group">
          <label for="email">{{ isBinding ? '邮箱' : '新邮箱' }}</label>
          <input 
            type="email" 
            id="email" 
            v-model="formData.email" 
            :placeholder="isBinding ? '请输入邮箱' : '请输入新邮箱'"
            required
          >
        </div>
        
        <!-- 密码（用于验证身份） -->
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="formData.password" 
            placeholder="请输入密码以验证身份"
            required
          >
        </div>
        
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="$router.back()" :disabled="loading">取消</button>
          <button type="submit" class="btn save-btn" :disabled="loading" :class="{ 'loading': loading }">
            {{ loading ? '处理中...' : (isBinding ? '绑定' : '更换') }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { sendSmsCode, bindEmail, changeEmail, getCurrentUser } from '../api/user'

export default {
  name: 'BindEmail',
  data() {
    return {
      isBinding: true, // 默认是绑定状态
      loading: false,
      currentEmail: '', // 当前用户的邮箱
      displayedCode: '',
      formData: {
        email: '',
        phone: '',
        phoneVerificationCode: '',
        password: ''
      }
    }
  },
  async mounted() {
    // 可以从路由参数或用户信息判断是否已绑定邮箱
    // 这里简化处理，通过路由参数判断
    if (this.$route.query.action === 'change') {
      this.isBinding = false;
    }
    try {
      // 获取当前用户信息，用于显示当前邮箱
      const userInfo = await getCurrentUser();
      if (userInfo.email) {
        this.currentEmail = userInfo.email;
      }
    } catch (error) {
      console.error('获取用户信息失败:', error);
    }
    // 页面加载时自动生成验证码
    this.generateCode()
  },
  methods: {
    // 邮箱格式验证
    validateEmail(email) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      return emailRegex.test(email);
    },
    
    // 手机号格式验证
    validatePhone(phone) {
      const phoneRegex = /^1[3-9]\d{9}$/;
      return phoneRegex.test(phone);
    },
    
    /** 按步骤映射绑定/修改邮箱错误信息 */
    getEmailErrorText(backendMessage) {
      // 后端在手机验证码缺失时返回“验证码不能为空”，这里明确为“手机验证码”
      if (backendMessage === '验证码不能为空') {
        return '请输入手机验证码'
      }
      const errorMap = {
        '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
        '手机号与用户绑定的手机号不一致': '手机号与账号绑定的手机号不一致，请重新输入',
        '密码错误': '密码错误，请重新输入',
        '邮箱已被其他用户使用': '该邮箱已被其他用户使用，请使用其他邮箱',
        '新邮箱不能与原邮箱相同': '新邮箱不能与当前邮箱相同',
        '用户不存在': '用户不存在，请重新登录',
        '未认证': '请先登录',
        '新邮箱不能为空': '请输入新邮箱',
        '手机号不能为空': '请输入手机号',
        '密码不能为空': '请输入密码',
        '邮箱不能为空': '请输入邮箱',
        '绑定邮箱失败': '绑定邮箱失败，请稍后重试',
        '修改邮箱失败': '修改邮箱失败，请稍后重试',
        '密码长度不足': '密码长度至少为6位'
      };
      return errorMap[backendMessage] || backendMessage || '操作失败，请稍后重试';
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
    
    async handleSubmit() {
      // 验证手机号是否为空
      if (!this.formData.phone) {
        this.$message.error('请输入手机号');
        return;
      }
      
      // 验证手机号格式
      if (!this.validatePhone(this.formData.phone)) {
        this.$message.error('请输入正确的手机号格式（11位数字）');
        return;
      }
      
      // 验证手机验证码是否为空
      if (!this.formData.phoneVerificationCode) {
        this.$message.error('请输入手机验证码');
        return;
      }
      
      // 验证手机验证码格式
      if (this.formData.phoneVerificationCode.length !== 4) {
        this.$message.error('验证码应为4位（0-9、a-z、A-Z）');
        return;
      }
      
      // 验证验证码是否正确（不区分大小写）
      if (this.formData.phoneVerificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
        this.$message.error('验证码错误，请重新输入');
        this.generateCode(); // 验证码错误后重新生成
        return;
      }
      
      // 验证邮箱是否为空
      if (!this.formData.email) {
        this.$message.error(this.isBinding ? '请输入邮箱' : '请输入新邮箱');
        return;
      }
      
      // 验证邮箱格式
      if (!this.validateEmail(this.formData.email)) {
        this.$message.error(this.isBinding ? '请输入正确的邮箱格式' : '请输入正确的新邮箱格式');
        return;
      }
      
      // 验证密码是否为空
      if (!this.formData.password) {
        this.$message.error('请输入密码以验证身份');
        return;
      }
      
      // 验证密码长度
      if (this.formData.password.length < 6) {
        this.$message.error('密码长度不能少于6位');
        return;
      }
      
      // 更换邮箱时，验证新邮箱不能与原邮箱相同
      if (!this.isBinding) {
        // 这里可以通过API获取当前用户信息，然后比较邮箱
        // 为了简化，我们可以在前端添加一个提示，后端也会进行验证
        // 这里添加一个简单的检查，确保用户不会不小心输入相同的邮箱
        if (this.currentEmail && this.formData.email === this.currentEmail) {
          this.$message.error('新邮箱不能与当前邮箱相同');
          return;
        }
      }
      
      this.loading = true;
      
      try {
        // 调用绑定/更换邮箱的API
        if (this.isBinding) {
          await bindEmail(this.formData);
          this.$message.success('邮箱绑定成功');
        } else {
          await changeEmail(this.formData);
          this.$message.success('邮箱更换成功');
        }
        
        this.$router.back();
      } catch (error) {
        console.error('操作失败:', error);
        let errorMessage = '操作失败，请稍后重试';
        if (error.response) {
          const data = error.response.data;
          if (typeof data === 'string') {
            errorMessage = data;
          } else if (data && data.message) {
            errorMessage = data.message;
          } else if (data && typeof data === 'object') {
            errorMessage = data.message || errorMessage;
          }
        } else if (error.message) {
          errorMessage = error.message;
        }
        this.$message.error(this.getEmailErrorText(errorMessage));
        this.generateCode(); // 其他条件错误也刷新验证码
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.bind-email-container {
  padding: 20px 0;
}

.bind-email-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.bind-email-form {
  background-color: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 20px;
}

.displayed-code {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  color: #e74c3c;
  font-weight: 600;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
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

.email-input-group {
  display: flex;
  gap: 10px;
}

.email-input-group input {
  flex: 1;
}

.verify-btn {
  padding: 0 16px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #fff;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 12px;
}

.verify-btn:hover:not(:disabled) {
  background-color: #e74c3c;
  color: #fff;
}

.verify-btn:disabled {
  border-color: #ddd;
  color: #999;
  cursor: not-allowed;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
}

.cancel-btn {
  padding: 10px 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  border-color: #95a5a6;
  color: #95a5a6;
}

.save-btn {
  padding: 10px 20px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #e74c3c;
  color: #fff;
  cursor: pointer;
  transition: background-color 0.3s;
}

.save-btn:hover {
  background-color: #c0392b;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .bind-email-form {
    padding: 20px;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .cancel-btn,
  .save-btn {
    width: 100%;
  }
}
</style>