<template>
  <div class="login-container">
    <div class="login-form">
      <h2>用户登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名/手机号</label>
          <input 
            type="text" 
            id="username" 
            v-model="loginForm.username" 
            placeholder="请输入用户名或手机号"
            required
          >
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="loginForm.password" 
            placeholder="请输入密码"
            required
          >
        </div>
        <div class="form-options">
          <label class="remember-me">
            <input type="checkbox" v-model="loginForm.remember">
            记住我
          </label>
          <router-link to="/forgot-password" class="forgot-password">忘记密码？</router-link>
        </div>
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <button type="submit" class="btn login-btn">登录</button>
        <div class="register-link">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { login, getCurrentUser } from '../api/user'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        remember: false
      },
      errorMessage: ''
    }
  },
  mounted() {
    const token = localStorage.getItem('token')
    if (token && token !== 'null' && token !== 'undefined') {
      const role = localStorage.getItem('role')
      if (role === '1' || role === '2') {
        this.$router.replace('/admin')
      } else {
        this.$router.replace('/')
      }
    } else if (this.$route.query.redirect) {
      this.errorMessage = '请先登录'
      this.$nextTick(() => {
        this.$message?.warning?.('请先登录')
      })
    }
  },
  methods: {
    async handleLogin() {
      if (!this.loginForm.username || !this.loginForm.password) {
        this.errorMessage = '请输入用户名和密码';
        return;
      }
      
      try {
        this.errorMessage = '';
        // 调用后端登录API
        const response = await login(this.loginForm);
        
        // 登录成功后，获取当前用户信息
        const userInfo = await getCurrentUser();
        if (userInfo) {
          // 存储用户信息到localStorage
          localStorage.setItem('userId', userInfo.id);
          localStorage.setItem('userInfo', JSON.stringify(userInfo));
          if (userInfo.role !== undefined && userInfo.role !== null) {
            localStorage.setItem('role', String(userInfo.role))
          }
          console.log('用户信息已存储:', userInfo);
        }
        
        // 根据来源或角色跳转：有 redirect 则回跳，否则管理员/商家 -> 管理端，其余 -> 首页
        const redirect = this.$route.query.redirect
        if (redirect && typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')) {
          this.$router.replace(redirect)
        } else if (userInfo.role === 1 || userInfo.role === 2) {
          this.$router.push('/admin')
        } else {
          this.$router.push('/')
        }
      } catch (error) {
        console.error('登录失败:', error);
        // 处理错误信息，提取message字段
        let errorMsg = '登录失败，请检查用户名和密码';
        if (error.response?.data) {
          const errorData = error.response.data;
          // 如果是对象，提取message字段
          if (typeof errorData === 'object') {
            errorMsg = errorData.message || errorMsg;
          } else if (typeof errorData === 'string') {
            // 如果是字符串，直接使用
            errorMsg = errorData;
          }
        }
        
        // 映射到更准确的错误提示
        const errorMap = {
          '用户名或密码错误': '您输入的用户名或密码不正确，请重新输入',
          '用户不存在': '该用户不存在，请检查用户名是否正确',
          '账号已被封禁': '您的账号已被封禁，请联系客服',
          '验证码错误': '验证码错误，请重新输入',
          '登录失败': '登录失败，请稍后重试',
          '未认证': '请先登录',
          '认证失败': '认证失败，请检查您的登录信息',
          'Token过期': '登录已过期，请重新登录',
          '系统错误': '系统暂时无法处理您的请求，请稍后重试'
        };
        
        // 使用映射的错误信息或默认错误信息
        errorMsg = errorMap[errorMsg] || errorMsg;
        this.errorMessage = errorMsg;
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
  max-width: 400px;
}

.login-form h2 {
  font-size: 24px;
  margin-bottom: 30px;
  text-align: center;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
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

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.remember-me {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
  cursor: pointer;
}

.remember-me input {
  margin-right: 5px;
}

.forgot-password {
  font-size: 14px;
  color: #e74c3c;
  text-decoration: none;
}

.forgot-password:hover {
  text-decoration: underline;
}

.error-message {
  background-color: #fee;
  color: #e74c3c;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 20px;
  font-size: 14px;
}

.btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.login-btn {
  background-color: #e74c3c;
  color: #fff;
  margin-bottom: 20px;
}

.login-btn:hover {
  background-color: #c0392b;
}

.register-link {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.register-link a {
  color: #e74c3c;
  text-decoration: none;
  margin-left: 5px;
}

.register-link a:hover {
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-form {
    padding: 30px 20px;
    margin: 0 20px;
  }

  .login-form h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }

  .form-group input {
    padding: 10px;
  }

  .btn {
    padding: 10px;
  }
}
</style>