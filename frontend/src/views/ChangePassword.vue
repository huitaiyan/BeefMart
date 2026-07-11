<template>
  <div class="change-password-container">
    <h2>修改密码</h2>
    <div class="change-password-form">
      <form @submit.prevent="handleSubmit">
        <!-- 当前密码 -->
        <div class="form-group">
          <label for="currentPassword">当前密码</label>
          <input 
            type="password" 
            id="currentPassword" 
            v-model="formData.currentPassword" 
            placeholder="请输入当前密码"
            required
          >
        </div>
        
        <!-- 新密码 -->
        <div class="form-group">
          <label for="newPassword">新密码</label>
          <input 
            type="password" 
            id="newPassword" 
            v-model="formData.newPassword" 
            placeholder="请输入新密码（至少6位）"
            minlength="6"
            required
          >
        </div>
        
        <!-- 确认新密码 -->
        <div class="form-group">
          <label for="confirmPassword">确认新密码</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="formData.confirmPassword" 
            placeholder="请再次输入新密码"
            minlength="6"
            required
          >
        </div>
        
        <!-- 手机号 -->
        <div class="form-group">
          <label for="phone">手机号</label>
          <input 
            type="tel" 
            id="phone" 
            v-model="formData.phone" 
            placeholder="请输入绑定的手机号"
            required
          >
        </div>
        
        <!-- 验证码 -->
        <div class="form-group">
          <label for="verificationCode">验证码</label>
          <div class="code-input">
            <input 
              type="text" 
              id="verificationCode" 
              v-model="formData.verificationCode" 
              placeholder="请输入验证码"
              maxlength="4"
              required
            >
            <span class="displayed-code" @click="generateCode" title="点击刷新验证码">{{ displayedCode }}</span>
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="$router.back()" :disabled="loading">取消</button>
          <button type="submit" class="btn save-btn" :disabled="loading" :class="{ 'loading': loading }">
            {{ loading ? '保存中...' : '保存' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { changePassword } from '../api/user'

export default {
  name: 'ChangePassword',
  data() {
    return {
      formData: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
        phone: '',
        verificationCode: ''
      },
      displayedCode: '',
      loading: false
    }
  },
  created() {
    // 页面加载时自动生成验证码
    this.generateCode()
  },
  methods: {
    /** 按步骤映射修改密码错误信息，便于用户知道是哪一步出错 */
    getChangePasswordErrorText(backendMessage) {
      const errorMap = {
        '当前密码错误': '当前密码错误，请重新输入',
        '新密码不能与当前密码相同': '新密码不能与当前密码相同，请设置不同的密码',
        '新密码长度至少为6位': '新密码长度至少为6位',
        '新密码不能为空': '请输入新密码',
        '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
        '验证码不能为空': '请输入验证码',
        '手机号与用户绑定的手机号不一致': '您输入的手机号与账号绑定的手机号不一致',
        '手机号不能为空': '请输入手机号',
        '当前密码不能为空': '请输入当前密码',
        '用户不存在': '用户不存在，请重新登录',
        '未认证': '请先登录',
        '密码修改失败': '保存新密码失败，请稍后重试',
        '保存新密码失败，请稍后重试': '保存新密码失败，请稍后重试',
        '密码长度不足': '新密码长度至少为6位',
        '密码格式错误': '密码强度不足，请包含字母和数字',
        '系统错误': '系统暂时无法处理您的请求，请稍后重试'
      };
      return errorMap[backendMessage] || backendMessage || '修改密码失败，请稍后重试';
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
      // 步骤1：当前密码不能为空
      if (!this.formData.currentPassword || !this.formData.currentPassword.trim()) {
        this.$message.error('请输入当前密码');
        this.generateCode()
        return;
      }

      // 步骤2：两次输入的新密码是否一致
      if (this.formData.newPassword !== this.formData.confirmPassword) {
        this.$message.error('两次输入的新密码不一致');
        this.generateCode()
        return;
      }
      
      // 步骤3：新密码长度
      if (this.formData.newPassword.length < 6) {
        this.$message.error('新密码长度至少为6位');
        this.generateCode()
        return;
      }
      
      // 步骤4：新密码不能与当前密码相同
      if (this.formData.currentPassword === this.formData.newPassword) {
        this.$message.error('新密码不能与当前密码相同');
        this.generateCode()
        return;
      }
      
      // 步骤5：手机号
      if (!this.formData.phone) {
        this.$message.error('请输入手机号');
        this.generateCode()
        return;
      }
      
      // 步骤6：验证码
      if (!this.formData.verificationCode) {
        this.$message.error('请输入验证码');
        this.generateCode()
        return;
      }
      if (this.formData.verificationCode.length !== 4) {
        this.$message.error('验证码应为4位（0-9、a-z、A-Z）');
        this.generateCode()
        return;
      }
      // 验证用户输入的验证码（不区分大小写）
      if (this.formData.verificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
        this.$message.error('验证码错误，请重新输入');
        // 重新生成验证码
        this.generateCode()
        this.formData.verificationCode = ''
        return
      }
      
      this.loading = true;
      
      try {
        // 调用修改密码的API
        const res = await changePassword(this.formData);
        // 兼容：若接口返回 200 但 message 非成功，按失败处理
        if (res && res.message && res.message !== '密码修改成功') {
          this.$message.error(this.getChangePasswordErrorText(res.message));
          this.generateCode()
          return;
        }
        this.$message.success('密码修改成功');
        this.$router.back();
      } catch (error) {
        console.error('修改密码失败:', error);
        let errorMessage = '修改密码失败，请稍后重试';
        
        // 解析错误信息（按步骤：原密码 / 新密码格式 / 验证码 / 手机号 / 保存失败 等）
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
        
        this.$message.error(this.getChangePasswordErrorText(errorMessage));
        this.generateCode()
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.change-password-container {
  padding: 20px 0;
}

.change-password-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.change-password-form {
  background-color: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 20px;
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
  .change-password-form {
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