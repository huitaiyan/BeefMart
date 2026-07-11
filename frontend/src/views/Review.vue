<template>
  <div class="review-container">
    <h2>评价商品</h2>
    
    <div v-if="loading" class="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    
    <div v-else-if="error" class="error">
      <el-icon><Warning /></el-icon>
      <span>{{ error }}</span>
      <el-button type="primary" @click="initData">重试</el-button>
    </div>
    
    <div v-else class="review-form">
      <!-- 订单信息 -->
      <div class="order-info">
        <h3>订单号：{{ orderNo }}</h3>
        <p>共 {{ orderItems.length }} 件商品</p>
      </div>
      
      <!-- 商品评价列表 -->
      <div class="products-review-list">
        <div v-for="(item, index) in orderItems" :key="item.id" class="product-review-item">
          <!-- 商品信息 -->
          <div class="product-info">
            <img :src="item.image" :alt="item.productName">
            <div class="product-details">
              <h3>{{ item.productName }}</h3>
              <p class="product-sku">{{ item.skuName || '默认规格' }}</p>
              <p class="product-price">¥{{ item.price }}</p>
            </div>
          </div>
          
          <!-- 评分 -->
          <div class="rating-section">
            <h3>商品评分</h3>
            <div class="rating-stars">
              <el-rate 
                v-model="item.rating" 
                :max="5" 
                :texts="['很差', '较差', '一般', '满意', '非常满意']" 
                show-text 
              />
            </div>
          </div>
          
          <!-- 评价内容 -->
          <div class="content-section">
            <h3>评价内容</h3>
            <el-input
              v-model="item.content"
              type="textarea"
              :rows="4"
              placeholder="请输入您的评价内容，分享您的使用体验..."
              maxlength="500"
              show-word-limit
            />
          </div>
          
          <!-- 上传图片 -->
          <div class="image-section">
            <h3>上传图片</h3>
            <el-upload
              class="image-upload"
              action="#"
              :auto-upload="false"
              :on-change="(file, fileList) => handleImageChange(file, fileList, index)"
              :on-remove="(file, fileList) => handleImageRemove(file, fileList, index)"
              :file-list="item.imageFileList"
              list-type="picture-card"
              :limit="5"
              :accept="'image/*'"
            >
              <el-icon><Plus /></el-icon>
              <template #tip>
                <div class="el-upload__tip">
                  最多上传5张图片，支持JPG、PNG格式
                </div>
              </template>
            </el-upload>
          </div>
          
          <!-- 匿名评价 -->
          <div class="anonymous-section">
            <el-checkbox v-model="item.isAnonymous">匿名评价</el-checkbox>
          </div>
          
          <div class="divider"></div>
        </div>
      </div>
      
      <!-- 提交按钮 -->
      <div class="submit-section">
        <el-button type="primary" @click="submitReview" :loading="submitting">
          提交评价
        </el-button>
        <el-button @click="goBack">取消</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { createReview, checkCanReview } from '../api/review'
import { getOrderDetail } from '../api/order'
import { Loading, Warning, Plus } from '@element-plus/icons-vue'

export default {
  name: 'Review',
  setup() {
    const loading = ref(false)
    const error = ref('')
    const submitting = ref(false)
    
    // 获取路由对象
    const route = useRoute()
    const router = useRouter()
    
    // 订单信息
    const orderNo = ref('')
    const orderItems = ref([])
    
    // 路由参数
    const orderId = ref(0)
    
    // 初始化数据
    const initData = async () => {
      loading.value = true
      error.value = ''
      
      try {
        // 获取路由参数
        orderId.value = parseInt(route.query.orderId || '0')
        const orderItemId = parseInt(route.query.orderItemId || '0')
        
        // 验证参数
        if (!orderId.value) {
          throw new Error('参数错误，无法评价')
        }
        
        // 获取订单详情，用于显示商品信息（兼容包装格式 data/body）
        const orderRes = await getOrderDetail(orderId.value)
        const order = orderRes?.data ?? orderRes?.body ?? orderRes
        if (!order || !order.orderNo) {
          throw new Error('获取订单详情失败')
        }
        const items = order.items || []

        // 填充订单信息
        orderNo.value = order.orderNo

        // 初始化订单项的评价数据
        if (orderItemId) {
          // 如果指定了订单项ID，只显示该商品
          const orderItem = items.find(item => item.id === orderItemId)
          if (!orderItem) {
            throw new Error('订单项不存在')
          }
          orderItems.value = [{
            ...orderItem,
            rating: 5,
            content: '',
            isAnonymous: false,
            imageUrls: [],
            imageFileList: []
          }]
        } else {
          // 否则显示所有商品
          orderItems.value = items.map(item => ({
            ...item,
            rating: 5,
            content: '',
            isAnonymous: false,
            imageUrls: [],
            imageFileList: []
          }))
        }
        
        // 检查是否有商品可以评价
        if (orderItems.value.length === 0) {
          throw new Error('该订单没有商品需要评价')
        }
        
      } catch (err) {
        error.value = err.message || '加载失败'
        ElMessage.error(err.message || '加载失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理图片上传
    const handleImageChange = async (file, fileList, index) => {
      orderItems.value[index].imageFileList = fileList
      
      // 如果没有文件，清空图片URL列表
      if (fileList.length === 0) {
        orderItems.value[index].imageUrls = []
        return
      }
      
      // 检查是否是新增的文件
      if (file.status === 'ready') {
        try {
          // 创建FormData对象
          const formData = new FormData()
          formData.append('file', file.raw)
          
          // 上传图片到阿里云OSS
          const response = await axios.post('/api/file/review-image', formData, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          })
          
          // 获取上传后的图片URL
          const imageUrl = response.data.url
          
          // 更新文件对象的url属性
          const updatedFileList = fileList.map(f => {
            if (f.uid === file.uid) {
              return {
                ...f,
                url: imageUrl,
                status: 'success'
              }
            }
            return f
          })
          
          // 更新文件列表和图片URL列表
          orderItems.value[index].imageFileList = updatedFileList
          orderItems.value[index].imageUrls = updatedFileList.map(f => f.url).filter(url => url)
        } catch (err) {
          console.error('图片上传失败:', err)
          ElMessage.error('图片上传失败，请重试')
          // 移除上传失败的文件
          orderItems.value[index].imageFileList = fileList.filter(f => f.uid !== file.uid)
          orderItems.value[index].imageUrls = orderItems.value[index].imageFileList.map(f => f.url).filter(url => url)
        }
      } else {
        // 文件已经上传成功，直接更新图片URL列表
        orderItems.value[index].imageUrls = fileList.map(f => f.url).filter(url => url)
      }
    }
    
    // 处理图片删除
    const handleImageRemove = (file, fileList, index) => {
      orderItems.value[index].imageFileList = fileList
      orderItems.value[index].imageUrls = fileList.map(f => f.url).filter(url => url)
    }
    
    // 提交评价
    const submitReview = async () => {
      // 表单验证
      for (let i = 0; i < orderItems.value.length; i++) {
        const item = orderItems.value[i]
        if (!item.rating) {
          ElMessage.error(`请为第 ${i + 1} 件商品选择评分`)
          return
        }
        
        if (!item.content.trim()) {
          ElMessage.error(`请为第 ${i + 1} 件商品输入评价内容`)
          return
        }
      }
      
      submitting.value = true
      
      try {
        // 批量提交评价
        const submitPromises = orderItems.value.map(item => {
          const submitData = {
            productId: Number(item.productId),
            orderId: Number(orderId.value),
            orderItemId: Number(item.id),
            rating: Number(item.rating),
            content: item.content,
            isAnonymous: item.isAnonymous,
            imageUrls: item.imageUrls
          }
          return createReview(submitData)
        })
        
        // 等待所有评价提交完成
        const results = await Promise.all(submitPromises)
        console.log('评价提交结果：', results)
        ElMessage.success('所有商品评价提交成功')
        
        // 跳转到订单列表页，并确保页面刷新
        setTimeout(() => {
          // 使用replace确保页面完全刷新，获取最新数据
          router.replace('/orders')
        }, 1500)
        
      } catch (err) {
        console.error('评价提交失败：', err)
        console.error('错误详情：', err.response?.data || err.message || err)
        ElMessage.error('评价提交失败：' + (err.response?.data || err.message || '未知错误'))
      } finally {
        submitting.value = false
      }
    }
    
    // 取消
    const goBack = () => {
      router.back()
    }
    
    // 页面加载时初始化数据
    onMounted(() => {
      initData()
    })
    
    return {
      loading,
      error,
      orderNo,
      orderItems,
      submitting,
      initData,
      handleImageChange,
      handleImageRemove,
      submitReview,
      goBack,
      // 返回图标组件
      Loading,
      Warning,
      Plus
    }
  }
}
</script>

<style scoped>
.review-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 8px;
}

.review-container h2 {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.loading, .error {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  gap: 10px;
}

.error {
  color: #f56c6c;
}

.order-info {
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 20px;
}

.order-info h3 {
  font-size: 16px;
  margin-bottom: 5px;
  color: #333;
}

.order-info p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.products-review-list {
  margin-bottom: 30px;
}

.product-review-item {
  margin-bottom: 30px;
  padding-bottom: 20px;
}

.product-info {
  display: flex;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 20px;
}

.product-info img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 20px;
}

.product-details h3 {
  font-size: 16px;
  margin-bottom: 8px;
  color: #333;
}

.product-sku {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.product-price {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
}

.rating-section, .content-section, .image-section, .anonymous-section {
  margin-bottom: 20px;
}

.rating-section h3, .content-section h3, .image-section h3 {
  font-size: 16px;
  margin-bottom: 15px;
  color: #333;
}

.rating-stars {
  padding: 10px 0;
}

.content-section textarea {
  width: 100%;
  border-radius: 4px;
}

.image-upload {
  margin: 10px 0;
}

.anonymous-section {
  padding: 10px 0;
}

.divider {
  height: 1px;
  background-color: #f0f0f0;
  margin-top: 20px;
}

.submit-section {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.submit-section .el-button {
  min-width: 120px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .review-container {
    padding: 10px;
  }
  
  .product-info {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .product-info img {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .submit-section {
    flex-direction: column;
    align-items: center;
  }
  
  .submit-section .el-button {
    width: 100%;
    max-width: 200px;
  }
}
</style>