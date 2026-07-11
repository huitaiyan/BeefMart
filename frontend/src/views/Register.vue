<template>
  <div class="register-container">
    <div class="register-form">
      <h2>用户注册</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>头像</label>
          <div class="avatar-upload">
            <div class="avatar-preview">
              <img :src="registerForm.avatar || 'https://picsum.photos/100/100'" alt="头像预览">
            </div>
            <input 
              type="file" 
              class="avatar-input" 
              accept="image/*" 
              @change="handleAvatarUpload"
            >
            <button type="button" class="btn upload-btn">上传头像</button>
          </div>
        </div>
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="registerForm.username" 
            placeholder="请输入用户名" 
            required
          >
        </div>
        <div class="form-group">
          <label for="name">姓名</label>
          <input 
            type="text" 
            id="name" 
            v-model="registerForm.name" 
            placeholder="请输入姓名" 
            required
          >
        </div>
        <div class="form-group">
          <label for="phone">手机号</label>
          <input 
            type="tel" 
            id="phone" 
            v-model="registerForm.phone" 
            placeholder="请输入手机号" 
            required
          >
        </div>
        <div class="form-group">
          <label for="verificationCode">验证码</label>
          <div class="code-input">
            <input 
              type="text" 
              id="verificationCode" 
              v-model="registerForm.verificationCode" 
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
            v-model="registerForm.password" 
            placeholder="请输入密码（6-20位）" 
            required
          >
        </div>
        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="registerForm.confirmPassword" 
            placeholder="请再次输入密码" 
            required
          >
        </div>
        <div class="form-options">
          <label class="agree-terms">
            <input type="checkbox" v-model="registerForm.agreeTerms">
            我已阅读并同意
            <a href="#">《用户协议》</a>和
            <a href="#">《隐私政策》</a>
          </label>
        </div>
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <button type="submit" class="btn register-btn">注册</button>
        <div class="login-link">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { register } from '../api/user'
import request from '../api/request'

export default {
  name: 'Register',
  data() {
    return {
      registerForm: {
        username: '',
        name: '',
        phone: '',
        verificationCode: '',
        password: '',
        confirmPassword: '',
        avatar: '',
        agreeTerms: false
      },
      errorMessage: '',
      displayedCode: '',
      uploading: false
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
    async handleRegister() {
      // 表单验证
      if (!this.registerForm.username) {
        this.errorMessage = '请输入用户名';
        this.generateCode()
        return;
      }
      if (this.registerForm.username.length < 3) {
        this.errorMessage = '用户名长度至少为3个字符';
        this.generateCode()
        return;
      }
      if (this.registerForm.username.length > 20) {
        this.errorMessage = '用户名长度不能超过20个字符';
        this.generateCode()
        return;
      }
      if (!this.registerForm.phone) {
        this.errorMessage = '请输入手机号';
        this.generateCode()
        return;
      }
      
      // 手机号格式验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(this.registerForm.phone)) {
        this.errorMessage = '请输入正确的手机号码格式';
        this.generateCode()
        return;
      }
      

      if (this.registerForm.password.length < 6) {
        this.errorMessage = '密码长度至少为6位';
        this.generateCode()
        return;
      }
      if (this.registerForm.password.length > 20) {
        this.errorMessage = '密码长度不能超过20位';
        this.generateCode()
        return;
      }
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        this.errorMessage = '两次输入的密码不一致';
        this.generateCode()
        return;
      }
      if (!this.registerForm.verificationCode) {
        this.errorMessage = '请输入验证码';
        this.generateCode()
        return;
      }
      if (this.registerForm.verificationCode.length !== 4) {
        this.errorMessage = '验证码应为4位（0-9、a-z、A-Z）';
        this.generateCode()
        return;
      }
      // 验证用户输入的验证码（不区分大小写）
      if (this.registerForm.verificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
        this.errorMessage = '验证码错误，请重新输入';
        this.generateCode()
        this.registerForm.verificationCode = ''
        return
      }
      if (!this.registerForm.agreeTerms) {
        this.errorMessage = '请阅读并同意用户协议和隐私政策';
        return;
      }

      try {
        this.errorMessage = '';
        // 调用后端API进行注册
        await register(this.registerForm);
        // 注册成功后跳转到登录页
        this.$message.success('注册成功，请登录');
        this.$router.push('/login');
      } catch (error) {
        console.error('注册失败:', error);
        // 处理错误信息，提取message字段
        let errorMsg = '注册失败，请稍后重试';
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
        
        // 映射到更友好的错误提示
        const errorMap = {
          '用户名已存在': '该用户名已被使用，请选择其他用户名',
          '手机号已被注册': '该手机号已被注册，请使用其他手机号',
          '邮箱已被注册': '该邮箱已被注册，请使用其他邮箱',
          '验证码错误或已过期': '验证码错误或已过期，请重新获取验证码',
          '验证码错误': '验证码错误，请重新输入',
          '验证码已过期': '验证码已过期，请重新获取',
          '手机号格式错误': '请输入正确的手机号码格式',
          '用户名格式错误': '用户名只能包含字母、数字和下划线',
          '密码格式错误': '密码强度不足，请包含字母和数字',
          '注册失败': '注册失败，请稍后重试',
          '系统错误': '系统暂时无法处理您的请求，请稍后重试'
        };
        
        errorMsg = errorMap[errorMsg] || errorMsg;
        this.errorMessage = errorMsg;
        this.generateCode()
      }
    },
    async handleAvatarUpload(event) {
      const file = event.target.files[0];
      if (file) {
        // 检查文件类型
        if (!file.type.startsWith('image/')) {
          this.$message.error('请上传图片文件');
          return;
        }
        
        // 检查文件大小
        if (file.size > 10 * 1024 * 1024) {
          this.$message.error('图片大小不能超过10MB');
          return;
        }
        
        this.uploading = true;
        try {
          // 创建FormData对象
          const formData = new FormData();
          formData.append('file', file);
          
          // 调用文件上传API
          const response = await request({
            url: '/file/avatar',
            method: 'post',
            data: formData
          });
          
          // 获取上传后的URL
          this.registerForm.avatar = response.url;
          this.$message.success('头像上传成功');
        } catch (error) {
          console.error('上传头像失败:', error);
          let errorMessage = '头像上传失败，请稍后重试';
          if (error.response) {
            const data = error.response.data;
            if (typeof data === 'string') {
              errorMessage = data;
            } else if (data && data.message) {
              errorMessage = data.message;
            }
          }
          this.$message.error(errorMessage);
          // 上传失败时使用本地预览
          const reader = new FileReader();
          reader.onload = (e) => {
            this.registerForm.avatar = e.target.result;
          };
          reader.readAsDataURL(file);
        } finally {
          this.uploading = false;
        }
      }
    },
    triggerAvatarUpload() {
      document.querySelector('.avatar-input').click();
    }
  }
}
</script>

<style scoped>
.register-container {
  min-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.register-form {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 450px;
}

.register-form h2 {
  font-size: 24px;
  margin-bottom: 30px;
  text-align: center;
  color: #333;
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

.form-options {
  margin-bottom: 20px;
}

.agree-terms {
  display: flex;
  align-items: flex-start;
  font-size: 14px;
  color: #666;
}

.agree-terms input {
  margin-right: 8px;
  margin-top: 2px;
}

.agree-terms a {
  color: #e74c3c;
  text-decoration: none;
}

.agree-terms a:hover {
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

.register-btn {
  background-color: #e74c3c;
  color: #fff;
  margin-bottom: 20px;
}

.register-btn:hover {
  background-color: #c0392b;
}

.login-link {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.login-link a {
  color: #e74c3c;
  text-decoration: none;
  margin-left: 5px;
}

.login-link a:hover {
  text-decoration: underline;
}

.avatar-upload {
  position: relative;
  display: inline-block;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 10px;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.upload-btn {
  width: 100px;
  padding: 8px;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-form {
    padding: 30px 20px;
    margin: 0 20px;
  }

  .register-form h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }

  .form-group input {
    padding: 10px;
  }

  .phone-input {
    flex-direction: column;
  }

  .send-code {
    padding: 10px;
    width: 100%;
  }

  .btn {
    padding: 10px;
  }

  .agree-terms {
    flex-direction: column;
    gap: 5px;
  }

  .avatar-preview {
    width: 80px;
    height: 80px;
  }

  .upload-btn {
    width: 80px;
    font-size: 12px;
  }
}
</style>