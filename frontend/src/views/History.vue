<template>
  <div class="history-container">
    <h2>浏览历史</h2>
    <div class="history-actions">
      <button class="btn clear-btn" @click="clearHistory">清空历史记录</button>
    </div>
    <div class="history-list" v-if="!loading">
      <div class="history-item" v-for="item in history" :key="item.id">
        <div class="history-image">
          <img :src="item.image" :alt="item.name">
        </div>
        <div class="history-info">
          <h4>{{ item.name }}</h4>
          <p class="history-price">¥{{ item.price }}</p>
          <p class="history-time">{{ item.viewTime }}</p>
          <div class="history-actions">
            <button class="btn add-cart-btn" @click="addToCart(item)">加入购物车</button>
            <button class="btn remove-btn" @click="removeFromHistory(item.id)">删除</button>
          </div>
        </div>
      </div>
      <div v-if="history.length === 0" class="empty-history">
        <i class="el-icon-time"></i>
        <p>暂无浏览历史</p>
      </div>
    </div>
    <div v-else class="loading-history">
      <p>加载中...</p>
    </div>
  </div>
</template>

<script>
import { getHistory, removeHistory, clearHistory } from '../api/history'
import { getProductDetail } from '../api/product'
import { addToCart as addToCartApi } from '../api/cart'

export default {
  name: 'History',
  data() {
    return {
      history: [],
      loading: false
    }
  },
  mounted() {
    this.fetchHistory();
  },
  methods: {
    async fetchHistory() {
      try {
        this.loading = true
        const response = await getHistory()
        console.log('浏览历史记录:', response)
        
        // 如果返回的是对象，取其data属性
        const records = typeof response === 'object' && response !== null ? response.data || response : response
        
        // 如果返回的是分页对象，取其records属性
        const historyItems = Array.isArray(records) ? records : (records.records || [])
        console.log('处理后的浏览历史记录:', historyItems)
        
        // 获取每个浏览历史商品的详细信息
        const historyWithDetails = await Promise.all(historyItems.map(async (item) => {
          try {
            // 调用商品详情API获取完整商品信息
            const product = await getProductDetail(item.productId || item.id)
            console.log(`获取商品 ${item.productId || item.id} 详情成功:`, product)
            
            // 返回包含完整商品信息的浏览历史项
            return {
              ...product,
              id: item.id, // 浏览历史记录ID
              productId: item.productId || item.id, // 商品ID
              viewTime: item.viewTime || new Date().toLocaleString() // 浏览时间
            }
          } catch (error) {
            console.error(`获取商品 ${item.productId || item.id} 详情失败:`, error)
            // 处理获取商品详情失败的情况，返回基本信息
            return {
              id: item.id,
              productId: item.productId || item.id,
              name: item.name || '未知商品',
              price: item.price || 0,
              image: item.image || 'https://via.placeholder.com/100',
              viewTime: item.viewTime || new Date().toLocaleString()
            }
          }
        }))
        
        this.history = historyWithDetails
      } catch (error) {
        console.error('获取浏览历史失败:', error)
        this.$message.error('获取浏览历史失败，请稍后重试')
        this.history = []
      } finally {
        this.loading = false
      }
    },
    async addToCart(item) {
      try {
        console.log('加入购物车:', item)
        // 调用API添加商品到购物车，默认数量为1
        await addToCartApi(item.productId || item.id, 1)
        this.$message.success('已加入购物车')
      } catch (error) {
        console.error('加入购物车失败:', error)
        this.$message.error('加入购物车失败，请稍后重试')
      }
    },
    async removeFromHistory(id) {
      try {
        await removeHistory(id)
        // 从本地列表中移除
        this.history = this.history.filter(item => item.id !== id)
        this.$message.success('已删除')
      } catch (error) {
        console.error('删除历史记录失败:', error)
        this.$message.error('删除历史记录失败，请稍后重试')
      }
    },
    async clearHistory() {
      if (confirm('确定要清空所有浏览历史吗？')) {
        try {
          await clearHistory()
          // 清空本地列表
          this.history = []
          this.$message.success('已清空浏览历史')
        } catch (error) {
          console.error('清空浏览历史失败:', error)
          this.$message.error('清空浏览历史失败，请稍后重试')
        }
      }
    }
  }
}
</script>

<style scoped>
.history-container {
  padding: 20px 0;
}

.history-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.history-actions {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}

.clear-btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.clear-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.loading-history {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 0;
  color: #999;
}

.history-item {
  display: flex;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.history-image {
  flex: 0 0 100px;
  margin-right: 20px;
}

.history-image img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
}

.history-info {
  flex: 1;
}

.history-info h4 {
  margin-bottom: 5px;
  color: #333;
}

.history-price {
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 5px;
}

.history-time {
  font-size: 12px;
  color: #999;
  margin-bottom: 15px;
}

.history-actions {
  display: flex;
  gap: 10px;
}

.add-cart-btn {
  padding: 6px 12px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #fff;
  color: #e74c3c;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 12px;
}

.add-cart-btn:hover {
  background-color: #e74c3c;
  color: #fff;
}

.remove-btn {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 12px;
}

.remove-btn:hover {
  border-color: #95a5a6;
  color: #95a5a6;
}

.empty-history {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-history i {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 15px;
}

.empty-history p {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .history-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .history-image {
    flex: none;
    margin-right: 0;
  }
  
  .history-image img {
    width: 100%;
    height: auto;
  }
}
</style>
