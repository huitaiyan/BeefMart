<template>
  <div class="bind-phone-container">
    <h2>{{ isBinding ? '绑定手机号' : '更换手机号' }}</h2>
    <div class="bind-phone-form">
      <form @submit.prevent="handleSubmit">
        <!-- 旧手机号（用于更换手机时验证身份） -->
        <div class="form-group" v-if="!isBinding">
          <label for="oldPhone">当前手机号</label>
          <div class="phone-input-group">
            <input 
              type="text" 
              id="oldPhone" 
              v-model="formData.oldPhone" 
              placeholder="请输入当前手机号"
              required
            >
          </div>
        </div>
        
        <!-- 旧手机号验证码（用于更换手机时验证身份） -->
        <div class="form-group" v-if="!isBinding">
          <label for="oldVerificationCode">验证码</label>
          <div class="code-input">
            <input 
              type="text" 
              id="oldVerificationCode" 
              v-model="formData.oldVerificationCode" 
              placeholder="请输入验证码"
              maxlength="4"
              required
            >
            <span class="displayed-code" @click="generateOldCode" title="点击刷新验证码">{{ displayedOldCode }}</span>
          </div>
        </div>
        
        <!-- 手机号 -->
        <div class="form-group">
          <label for="phone">{{ isBinding ? '手机号' : '新手机号' }}</label>
          <input 
            type="text" 
            id="phone" 
            v-model="formData.phone" 
            :placeholder="isBinding ? '请输入手机号' : '请输入新手机号'"
            required
          >
        </div>
        
        <!-- 手机验证码（仅绑定手机时需要） -->
        <div class="form-group" v-if="isBinding">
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
        
        <!-- 密码（用于更换手机时验证身份） -->
        <div class="form-group" v-if="!isBinding">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="formData.password" 
            placeholder="请输入密码以验证身份"
            required
            minlength="6"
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
import { sendSmsCode, bindPhone, changePhone } from '../api/user'

export default {
  name: 'BindPhone',
  data() {
    return {
      isBinding: true, // 默认是绑定状态
      displayedCode: '',
      displayedOldCode: '',
      loading: false,
      formData: {
        phone: '',
        verificationCode: '',
        oldPhone: '',
        oldVerificationCode: '',
        password: ''
      }
    }
  },
  mounted() {
    // 可以从路由参数或用户信息判断是否已绑定手机
    // 这里简化处理，通过路由参数判断
    if (this.$route.query.action === 'change') {
      this.isBinding = false;
    }
    // 页面加载时自动生成验证码
    this.generateCode()
    this.generateOldCode()
  },
  methods: {
    // 手机号格式验证
    validatePhone(phone) {
      const phoneRegex = /^1[3-9]\d{9}$/;
      return phoneRegex.test(phone);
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
    
    generateOldCode() {
      // 生成4位随机验证码（0-9、a-z、A-Z）
      const chars = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
      let code = ''
      for (let i = 0; i < 4; i++) {
        code += chars.charAt(Math.floor(Math.random() * chars.length))
      }
      this.displayedOldCode = code
      console.log('生成的旧手机号验证码:', code)
    },
    
    /** 按步骤映射绑定/修改手机错误信息 */
    getPhoneErrorText(backendMessage) {
      // 注意：后端在多处会返回同一句“验证码不能为空”，这里按当前流程区分提示
      if (backendMessage === '验证码不能为空') {
        return this.isBinding ? '请输入验证码' : '请输入当前手机号验证码'
      }
      const errorMap = {
        '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
        '手机号已被其他用户使用': '该手机号已被其他用户使用，请使用其他手机号',
        '密码错误': '密码错误，请重新输入',
        '当前用户未绑定手机号': '当前用户未绑定手机号，无法更换',
        '当前手机号与账号绑定的手机号不一致': '当前手机号与账号绑定的手机号不一致，请重新输入',
        '新手机号不能与原手机号相同': '新手机号不能与当前手机号相同',
        '用户不存在': '用户不存在，请重新登录',
        '未认证': '请先登录',
        '新手机号不能为空': '请输入新手机号',
        '密码不能为空': '请输入密码',
        '当前手机号不能为空': '请输入当前手机号',
        '手机号不能为空': '请输入手机号',
        '绑定手机号失败': '绑定手机号失败，请稍后重试',
        '修改手机号失败': '修改手机号失败，请稍后重试',
        '密码长度不足': '密码长度至少为6位'
      };
      return errorMap[backendMessage] || backendMessage || '操作失败，请稍后重试';
    },
    async handleSubmit() {
      // 验证手机号是否为空
      if (!this.formData.phone) {
        this.$message.error(this.isBinding ? '请输入手机号' : '请输入新手机号');
        this.generateCode()
        return;
      }
      
      // 验证手机号格式
      if (!this.validatePhone(this.formData.phone)) {
        this.$message.error(this.isBinding ? '请输入正确的手机号格式（11位数字）' : '请输入正确的新手机号格式（11位数字）');
        this.generateCode()
        return;
      }
      

      
      // 更换手机号时的验证
      if (!this.isBinding) {
        // 验证当前手机号是否为空
        if (!this.formData.oldPhone) {
          this.$message.error('请输入当前手机号');
          this.generateOldCode()
          return;
        }
        
        // 验证当前手机号格式
        if (!this.validatePhone(this.formData.oldPhone)) {
          this.$message.error('请输入正确的当前手机号格式（11位数字）');
          this.generateOldCode()
          return;
        }
        

        
        // 验证密码是否为空
        if (!this.formData.password) {
          this.$message.error('请输入密码以验证身份');
          this.generateOldCode()
          return;
        }
        
        // 验证密码长度
        if (this.formData.password.length < 6) {
          this.$message.error('密码长度不能少于6位');
          this.generateOldCode()
          return;
        }
        
        // 验证新手机号是否与当前手机号相同
        if (this.formData.phone === this.formData.oldPhone) {
          this.$message.error('新手机号不能与当前手机号相同');
          this.generateOldCode()
          return;
        }
        // 验证当前手机号验证码是否为空
        if (!this.formData.oldVerificationCode) {
          this.$message.error('请输入当前手机号的验证码');
          this.generateOldCode()
          return;
        }

        // 验证当前手机号验证码格式
        if (this.formData.oldVerificationCode.length !== 4) {
          this.$message.error('验证码应为4位（0-9、a-z、A-Z）');
          this.generateOldCode()
          return;
        }

        // 验证用户输入的旧手机号验证码（不区分大小写）
        if (this.formData.oldVerificationCode.toLowerCase() !== this.displayedOldCode.toLowerCase()) {
          this.$message.error('验证码错误，请重新输入');
          this.generateOldCode()
          this.formData.oldVerificationCode = ''
          return
        }
        // 绑定手机号时需要验证验证码
        if (this.isBinding) {

          // 验证验证码格式
          if (this.formData.verificationCode.length !== 4) {
            this.$message.error('验证码应为4位（0-9、a-z、A-Z）');
            this.generateCode()
            return;
          }

          // 验证用户输入的验证码（不区分大小写）
          if (this.formData.verificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
            this.$message.error('验证码错误，请重新输入');
            this.generateCode()
            this.formData.verificationCode = ''
            return
          }
        }
      }
      
      this.loading = true;
      
      try {
        // 调用绑定/更换手机的API
        if (this.isBinding) {
          await bindPhone(this.formData);
          this.$message.success('手机号绑定成功');
        } else {
          await changePhone(this.formData);
          this.$message.success('手机号更换成功');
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
        this.$message.error(this.getPhoneErrorText(errorMessage));
        // 错误时刷新验证码
        this.generateCode()
        this.generateOldCode()
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.bind-phone-container {
  padding: 20px 0;
}

.bind-phone-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.displayed-code {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  color: #e74c3c;
  font-weight: 600;
}

.bind-phone-form {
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

.phone-input-group {
  display: flex;
  gap: 10px;
}

.phone-input-group input {
  flex: 1;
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
  .bind-phone-form {
    padding: 20px;
  }
  
  .phone-input-group {
    flex-direction: column;
  }
  
  .verify-btn {
    padding: 12px;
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