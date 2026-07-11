<template>
  <div class="forgot-container">
    <div class="forgot-form">
      <h2>忘记密码</h2>
      <p class="hint">请输入用户名和注册手机号，确认属于同一账号后可重置密码</p>
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            placeholder="请输入用户名"
            autocomplete="username"
          >
        </div>
        <div class="form-group">
          <label for="phone">手机号</label>
          <input
            type="text"
            id="phone"
            v-model="form.phone"
            placeholder="请输入注册时使用的手机号"
            maxlength="11"
          >
        </div>
        <div class="form-group">
          <label for="code">验证码</label>
          <div class="code-input">
            <input type="text" id="code" v-model="form.code" placeholder="请输入验证码" maxlength="4">
            <span class="displayed-code" @click="generateCode" title="点击刷新验证码">{{ displayedCode }}</span>
          </div>
        </div>
        <div class="form-group">
          <label for="newPassword">新密码</label>
          <input type="password" id="newPassword" v-model="form.newPassword" placeholder="请输入新密码（不少于6位）">
        </div>
        <div class="form-group">
          <label for="confirm">确认新密码</label>
          <input type="password" id="confirm" v-model="form.confirm" placeholder="请再次输入新密码">
        </div>
        <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
        <button type="submit" class="btn submit-btn" :disabled="loading">{{ loading ? '提交中...' : '重置密码' }}</button>
        <div class="back-link">
          <router-link to="/login">返回登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { forgotPasswordReset } from '../api/user'

const PHONE_REG = /^1[3-9]\d{9}$/

export default {
  name: 'ForgotPassword',
  data() {
    return {
      form: { username: '', phone: '', code: '', newPassword: '', confirm: '' },
      displayedCode: '',
      errorMessage: '',
      loading: false
    }
  },
  created() {
    // 页面加载时自动生成验证码
    this.generateCode()
  },
  methods: {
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
      this.errorMessage = ''
      const { username, phone, code, newPassword, confirm } = this.form
      const u = (username || '').trim()
      const p = (phone || '').trim()
      const c = (code || '').trim()
      if (!u) {
        this.errorMessage = '请输入用户名'
        this.generateCode()
        return
      }
      if (!p) {
        this.errorMessage = '请输入手机号'
        this.generateCode()
        return
      }
      if (!PHONE_REG.test(p)) {
        this.errorMessage = '请输入正确的11位手机号'
        this.generateCode()
        return
      }

      if (!newPassword || newPassword.length < 6) {
        this.errorMessage = '新密码不能少于6位'
        this.generateCode()
        return
      }
      if (newPassword !== confirm) {
        this.errorMessage = '两次输入的密码不一致'
        this.generateCode()
        return
      }
      if (!c) {
        this.errorMessage = '请输入验证码'
        this.generateCode()
        return
      }
      if (c.length !== 4) {
        this.errorMessage = '验证码应为4位（0-9、a-z、A-Z）'
        this.generateCode()
        return
      }
      // 验证用户输入的验证码（不区分大小写）
      if (c.toLowerCase() !== this.displayedCode.toLowerCase()) {
        this.errorMessage = '验证码错误，请重新输入'
        this.generateCode()
        this.form.code = ''
        return
      }
      this.loading = true
      try {
        await forgotPasswordReset({ username: u, phone: p, code: c, newPassword })
        this.$message.success('密码重置成功，请使用新密码登录')
        this.$router.replace('/login')
      } catch (e) {
        console.error('重置密码失败:', e);
        let errorMessage = '重置失败，请稍后重试';
        const d = e.response && e.response.data;
        if (typeof d === 'string') {
          errorMessage = d;
        } else if (d && d.message) {
          errorMessage = d.message;
        } else if (e.message) {
          errorMessage = e.message;
        }
        
        // 按步骤映射错误提示
        const errorMap = {
          '用户名不能为空': '请输入用户名',
          '用户名不存在': '用户名不存在，请检查输入是否正确',
          '用户名与手机号不匹配，请确认属于同一账号': '用户名与手机号不匹配，请确认属于同一账号',
          '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
          '该手机号未注册': '该手机号未注册，请检查输入是否正确',
          '手机号不能为空': '请输入手机号',
          '验证码不能为空': '请输入验证码',
          '新密码长度不能少于6位': '新密码长度至少为6位',
          '手机号格式错误': '请输入正确的手机号码格式',
          '验证码格式错误': '验证码应为6位数字',
          '系统错误': '系统暂时无法处理您的请求，请稍后重试'
        };
        errorMessage = errorMap[errorMessage] || errorMessage;
        console.log('最终错误信息:', errorMessage);
        this.errorMessage = errorMessage;
        this.generateCode()
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.forgot-container {
  min-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}
.forgot-form {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  width: 100%;
  max-width: 400px;
}
.forgot-form h2 { font-size: 24px; margin-bottom: 8px; text-align: center; color: #333; }
.hint { font-size: 13px; color: #666; margin-bottom: 24px; text-align: center; }
.form-group { margin-bottom: 20px; }
.displayed-code { display: block; margin-bottom: 6px; font-size: 13px; color: #e74c3c; font-weight: 600; }
.form-group label { display: block; margin-bottom: 8px; font-size: 14px; color: #666; }
.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}
.form-group input:focus {
  outline: none;
  border-color: #e74c3c;
  box-shadow: 0 0 0 2px rgba(231,76,60,0.1);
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
.error-message { background: #fee; color: #e74c3c; padding: 10px; border-radius: 4px; margin-bottom: 20px; font-size: 14px; }
.submit-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  background: #e74c3c;
  color: #fff;
  margin-bottom: 16px;
}
.submit-btn:hover:not(:disabled) { background: #c0392b; }
.submit-btn:disabled { opacity: 0.7; cursor: not-allowed; }
.back-link { text-align: center; font-size: 14px; }
.back-link a { color: #e74c3c; text-decoration: none; }
.back-link a:hover { text-decoration: underline; }
</style>
