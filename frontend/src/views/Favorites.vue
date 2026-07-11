<template>
  <div class="favorites-container">
    <h2>我的收藏</h2>
    <div class="favorites-list" v-if="!loading">
      <div class="favorite-item" v-for="item in favorites" :key="item.id" @click="goToProductDetail(item.productId || item.id)">
        <div class="favorite-image">
          <img :src="item.image" :alt="item.name">
        </div>
        <div class="favorite-info">
          <h4>{{ item.name }}</h4>
          <p class="favorite-price">¥{{ item.price }}</p>
          <p class="favorite-desc">{{ item.description }}</p>
          <div class="favorite-actions">
            <button class="btn add-cart-btn" @click.stop="addToCart(item)">加入购物车</button>
            <button class="btn remove-btn" @click.stop="removeFromFavorites(item.productId)">取消收藏</button>
          </div>
        </div>
      </div>
      <div v-if="favorites.length === 0" class="empty-favorites">
        <i class="el-icon-star-off"></i>
        <p>暂无收藏商品</p>
      </div>
    </div>
    <div v-else class="loading-favorites">
      <p>加载中...</p>
    </div>
  </div>
</template>

<script>
import { getFavorites, removeFavorite } from '../api/favorite'
import { getProductDetail } from '../api/product'
import { addToCart as addToCartApi } from '../api/cart'

export default {
  name: 'Favorites',
  data() {
    return {
      favorites: [],
      loading: false
    }
  },
  mounted() {
    this.fetchFavorites();
  },
  methods: {
    async fetchFavorites() {
      try {
        this.loading = true
        // 获取收藏列表
        const favoriteRecords = await getFavorites()
        console.log('收藏记录:', favoriteRecords)
        
        // 如果返回的是对象，取其data属性
        const records = typeof favoriteRecords === 'object' && favoriteRecords !== null ? favoriteRecords.data || favoriteRecords : favoriteRecords
        
        // 如果返回的是分页对象，取其records属性
        const favoriteItems = Array.isArray(records) ? records : (records.records || [])
        console.log('处理后的收藏记录:', favoriteItems)
        
        // 获取每个收藏商品的详细信息
        const favoritesWithDetails = await Promise.all(favoriteItems.map(async (item) => {
          try {
            // 调用商品详情API获取完整商品信息
            const productId = item.productId || item.id
            const product = await getProductDetail(productId)
            console.log(`获取商品 ${productId} 详情成功:`, product)
            
            // 返回包含完整商品信息的收藏项
            return {
              ...product,
              id: item.id, // 收藏记录ID
              productId: productId // 商品ID
            }
          } catch (error) {
            console.error(`获取商品 ${item.productId || item.id} 详情失败:`, error)
            // 处理获取商品详情失败的情况，返回基本信息
            return {
              id: item.id,
              productId: item.productId || item.id,
              name: item.name || '未知商品',
              price: item.price || 0,
              description: item.description || '暂无描述',
              image: item.image || 'https://via.placeholder.com/100'
            }
          }
        }))
        
        this.favorites = favoritesWithDetails
        console.log('最终收藏列表:', this.favorites)
      } catch (error) {
        console.error('获取收藏失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        this.$message.error('获取收藏失败，请稍后重试')
        this.favorites = []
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
    async removeFromFavorites(productId) {
      if (confirm('确定要取消收藏吗？')) {
        try {
          await removeFavorite(productId)
          // 从本地列表中移除
          this.favorites = this.favorites.filter(item => item.productId !== productId)
          this.$message.success('已取消收藏')
        } catch (error) {
          console.error('取消收藏失败:', error)
          this.$message.error('取消收藏失败，请稍后重试')
        }
      }
    },
    goToProductDetail(productId) {
      console.log('跳转到商品详情页:', productId)
      this.$router.push(`/product/${productId}`)
    }
  }
}
</script>

<style scoped>
.favorites-container {
  padding: 20px 0;
}

.favorites-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.loading-favorites {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 0;
  color: #999;
}

.favorite-item {
  display: flex;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.favorite-image {
  flex: 0 0 100px;
  margin-right: 20px;
}

.favorite-image img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
}

.favorite-info {
  flex: 1;
}

.favorite-info h4 {
  margin-bottom: 5px;
  color: #333;
}

.favorite-price {
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 5px;
}

.favorite-desc {
  font-size: 12px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.4;
}

.favorite-actions {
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

.empty-favorites {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-favorites i {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 15px;
}

.empty-favorites p {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .favorite-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .favorite-image {
    flex: none;
    margin-right: 0;
  }
  
  .favorite-image img {
    width: 100%;
    height: auto;
  }
}
</style>
