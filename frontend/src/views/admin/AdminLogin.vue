<template>
  <div class="login-container">
    <div class="login-form">
      <h2>管理员登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">账号</label>
          <input id="username" v-model="form.username" placeholder="请输入账号" required />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input id="password" type="password" v-model="form.password" placeholder="请输入密码" required />
        </div>
        <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
        <button type="submit" class="btn login-btn">登录</button>
      </form>
    </div>
  </div>
</template>

<script>
import { login, getCurrentUser } from '../../api/user'

export default {
  name: 'AdminLogin',
  data() {
    return {
      form: { username: 'admin', password: 'admin' },
      errorMessage: ''
    }
  },
  methods: {
    async handleLogin() {
      try {
        this.errorMessage = ''
        await login(this.form)
        const me = await getCurrentUser()
        if (!me || (Number(me.role) !== 1 && Number(me.role) !== 2)) {
          this.errorMessage = '该账号无管理后台权限（仅管理员或商家可登录）'
          return
        }
        localStorage.setItem('userId', me.id)
        localStorage.setItem('userInfo', JSON.stringify(me))
        localStorage.setItem('role', String(me.role))
        this.$router.replace('/admin/stats')
      } catch (e) {
        console.error(e)
        this.errorMessage = '登录失败，请检查账号密码'
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.login-form {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 420px;
}

.login-form h2 {
  font-size: 22px;
  margin-bottom: 26px;
  text-align: center;
  color: #333;
}

.form-group {
  margin-bottom: 18px;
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
}

.error-message {
  background-color: #fee;
  color: #e74c3c;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 16px;
  font-size: 14px;
}

.btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}

.login-btn {
  background-color: #e74c3c;
  color: #fff;
}

.tip {
  margin-top: 14px;
  color: #999;
  text-align: center;
  font-size: 12px;
}
</style>

