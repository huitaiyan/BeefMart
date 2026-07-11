<template>
  <div class="edit-profile-container">
    <h2>编辑个人信息</h2>
    
    <div class="edit-profile-form">
      <form @submit.prevent="handleSubmit">
        <!-- 头像上传 -->
        <div class="form-group">
          <label>头像</label>
          <div class="avatar-upload">
            <div class="avatar-preview">
              <img :src="formData.avatar || 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjUwIiB5PSI1NSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9IkFyaWFsIiBmb250LXNpemU9IjIwIiBmaWxsPSIjOTU5NWE2Ij7kuIDnlLXliLDku7fmm7TkuIE8L3RleHQ+PC9zdmc+'" alt="用户头像">
            </div>
            <input type="file" ref="fileInput" class="avatar-input" @change="handleAvatarUpload">
            <button type="button" class="btn upload-btn" @click="triggerFileInput">上传头像</button>
          </div>
        </div>
        
        <!-- 用户名 -->
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="formData.username" 
            placeholder="请输入用户名"
            @blur="validateUsername"
          >
          <div v-if="usernameError" class="error-message">{{ usernameError }}</div>
        </div>
        
        <!-- 真实姓名 -->
        <div class="form-group">
          <label for="name">真实姓名</label>
          <input 
            type="text" 
            id="name" 
            v-model="formData.name" 
            placeholder="请输入真实姓名"
          >
        </div>
        
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="$router.back()">取消</button>
          <button type="submit" class="btn save-btn">保存</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { getCurrentUser, updateUser } from '../api/user'
import request from '../api/request'
import axios from 'axios'

export default {
  name: 'EditProfile',
  data() {
    return {
      formData: {
        username: '',
        name: '',
        avatar: ''
      },
      uploadLoading: false,
      usernameError: '',
      originalUsername: ''
    }
  },
  mounted() {
    this.fetchUserInfo()
  },
  methods: {
    async fetchUserInfo() {
      try {
        const userInfo = await getCurrentUser()
        this.formData = {
          username: userInfo.username || '',
          name: userInfo.name || '',
          avatar: userInfo.avatar || ''
        }
        this.originalUsername = userInfo.username || ''
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.$message.error('获取用户信息失败，请稍后重试')
      }
    },
    async handleAvatarUpload(e) {
      const file = e.target.files[0]
      if (file) {
        // 验证文件类型
        const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
        if (!allowedTypes.includes(file.type)) {
          this.$message.error('请上传有效的图片文件（JPG、PNG、GIF、WebP）')
          return
        }
        
        // 验证文件大小（10MB）
        if (file.size > 10 * 1024 * 1024) {
          this.$message.error('图片文件大小不能超过10MB')
          return
        }
        
        this.uploadLoading = true
        try {
          // 创建FormData对象
          const formData = new FormData()
          formData.append('file', file)
          
          // 使用request实例发送请求，确保正确处理文件上传
          const uploadUrl = '/file/avatar'
          
          const config = {
            url: uploadUrl,
            method: 'post',
            data: formData,
            timeout: 30000,
            maxContentLength: 10 * 1024 * 1024
          }
          
          const response = await request(config)
          // 处理响应
          if (response && response.url) {
            this.formData.avatar = response.url
            this.$message.success('头像上传成功')
          } else {
            this.$message.error('头像上传失败，返回格式错误')
          }
        } catch (error) {
          console.error('上传头像失败:', error)
          let errorMessage = '上传头像失败，请稍后重试'
          if (error.response) {
            if (error.response.status === 400) {
              errorMessage = '上传参数错误，请检查文件'
            } else if (error.response.status === 413) {
              errorMessage = '文件大小超过限制'
            } else if (error.response.status === 500) {
              errorMessage = '服务器上传失败，请稍后重试'
            }
          }
          this.$message.error(errorMessage)
        } finally {
          this.uploadLoading = false
        }
      }
    },
    async validateUsername() {
      const username = this.formData.username.trim()
      if (!username) {
        this.usernameError = '用户名不能为空'
        return false
      }
      if (username.length < 3) {
        this.usernameError = '用户名长度至少为3个字符'
        return false
      }
      if (username.length > 20) {
        this.usernameError = '用户名长度不能超过20个字符'
        return false
      }
      if (username === this.originalUsername) {
        this.usernameError = ''
        return true
      }
      try {
        const response = await request({
          url: '/auth/check-username',
          method: 'get',
          params: { username }
        })
        if (response.available) {
          this.usernameError = ''
          return true
        } else {
          this.usernameError = '用户名已被使用'
          return false
        }
      } catch (error) {
        console.error('验证用户名失败:', error)
        this.usernameError = '验证用户名失败，请稍后重试'
        return false
      }
    },
    async handleSubmit() {
      try {
        // 验证用户名
        const isValid = await this.validateUsername()
        if (!isValid) {
          return
        }
        // 传递所有需要更新的字段，包括头像和用户名
        const updateData = {
          username: this.formData.username,
          name: this.formData.name,
          avatar: this.formData.avatar
        }
        await updateUser(updateData)
        this.$message.success('个人信息更新成功')
        this.$router.back()
      } catch (error) {
        console.error('更新个人信息失败:', error)
        this.$message.error('更新个人信息失败，请稍后重试')
      }
    },
    triggerFileInput() {
      // 触发文件输入框的点击事件
      this.$refs.fileInput.click()
    }
  }
}
</script>

<style scoped>
.edit-profile-container {
  padding: 20px 0;
}

.edit-profile-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.edit-profile-form {
  background-color: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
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

/* 头像上传 */
.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 1px solid #ddd;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-input {
  display: none;
}

.upload-btn {
  padding: 8px 16px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #fff;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-btn:hover {
  background-color: #e74c3c;
  color: #fff;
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

.error-message {
  color: #e74c3c;
  font-size: 12px;
  margin-top: 5px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .edit-profile-form {
    padding: 20px;
  }

  .avatar-upload {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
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