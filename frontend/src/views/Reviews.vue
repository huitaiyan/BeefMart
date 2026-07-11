<template>
  <div class="reviews-container">
    <h2>我的评价</h2>
    <div v-if="loading" class="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    <div v-else-if="error" class="error-msg">
      <span>{{ error }}</span>
      <el-button type="primary" @click="fetchReviews">重试</el-button>
    </div>
    <div v-else class="reviews-list">
      <div class="review-item" v-for="review in reviews" :key="String(review.id)">
        <div class="review-product">
          <div class="review-image">
            <img :src="review.productImage || 'https://via.placeholder.com/100'" :alt="review.productName || '商品图片'">
          </div>
          <div class="review-product-info">
            <h4>{{ review.productName || '未知商品' }}</h4>
            <p class="review-product-spec">{{ review.productSpec }}</p>
          </div>
          <div class="review-actions">
            <button class="btn delete-btn" @click="handleDeleteReview(review.id != null ? String(review.id) : '')">
              删除
            </button>
          </div>
        </div>
        <div class="review-content">
          <div class="review-rating">
            <i class="el-icon-star" v-for="i in 5" :key="i" :class="{ 'active': i <= (review.rating || 0) }"></i>
            <span class="rating-text">{{ getRatingText(review.rating || 0) }}</span>
          </div>
          <p class="review-text">{{ review.content || '暂无评价内容' }}</p>
          <div class="review-images" v-if="review.images && review.images.length > 0">
            <img :src="image" :alt="'评价图片'" v-for="(image, index) in review.images" :key="index" class="review-image-item">
          </div>
          <p class="review-time">{{ review.createTime || '未知时间' }}</p>
        </div>
      </div>
      <div v-if="reviews.length === 0" class="empty-reviews">
        <i class="el-icon-message"></i>
        <p>暂无评价</p>
      </div>
    </div>
  </div>
</template>

<script>
import { getReviewsByUser, deleteReview } from '../api/review'
import { Loading } from '@element-plus/icons-vue'

export default {
  name: 'Reviews',
  components: { Loading },
  data() {
    return {
      reviews: [],
      loading: false,
      error: ''
    }
  },
  mounted() {
    this.fetchReviews()
  },
  methods: {
    async fetchReviews() {
      this.loading = true
      this.error = ''
      try {
        const response = await getReviewsByUser()
        // 兼容多种返回格式：直接数组、{ data: [] }、{ records: [] } 等
        const list = Array.isArray(response)
          ? response
          : (response?.data ?? response?.records ?? response?.body ?? [])
        if (!Array.isArray(list)) {
          this.reviews = []
          return
        }
        this.reviews = list.map(review => {
          let images = []
          if (review.imageUrls) {
            if (Array.isArray(review.imageUrls)) {
              images = review.imageUrls.filter(url => url && url.trim() !== '')
            } else if (typeof review.imageUrls === 'string') {
              images = review.imageUrls.split(',').filter(url => url && url.trim() !== '')
            }
          }
          return {
            ...review,
            images,
            productSpec: review.productSpec || '默认规格'
          }
        })
      } catch (error) {
        console.error('获取评价失败:', error)
        this.error = error?.response?.data?.message || error?.message || '获取评价失败，请稍后重试'
      } finally {
        this.loading = false
      }
    },

    getRatingText(rating) {
      const ratingMap = { 1: '很差', 2: '较差', 3: '一般', 4: '满意', 5: '非常满意' }
      return ratingMap[rating] || '未评分'
    },

    async handleDeleteReview(reviewId) {
      const id = reviewId != null ? String(reviewId) : ''
      if (!id || id === 'undefined') {
        this.$message.error('评价ID无效')
        return
      }
      if (!confirm('确定要删除这条评价吗？')) return
      try {
        await deleteReview(id)
        this.$message.success('评价删除成功')
        this.fetchReviews()
      } catch (error) {
        console.error('删除评价失败:', error)
        const msg = error?.response?.data?.message ?? error?.response?.data ?? error?.message
        this.$message.error(typeof msg === 'string' ? msg : '评价删除失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.reviews-container {
  padding: 20px 0;
}

.reviews-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.loading, .error-msg {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  gap: 10px;
}

.error-msg {
  color: #f56c6c;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.review-product {
  display: flex;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.review-image {
  flex: 0 0 80px;
  margin-right: 15px;
}

.review-image img {
  width: 100%;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.review-product-info {
  flex: 1;
}

.review-product-info h4 {
  margin-bottom: 5px;
  color: #333;
}

.review-product-spec {
  font-size: 12px;
  color: #666;
}

.review-rating {
  margin-bottom: 10px;
}

.review-rating i {
  color: #ddd;
  font-size: 16px;
  margin-right: 2px;
}

.review-rating i.active {
  color: #f39c12;
}

.review-text {
  margin-bottom: 15px;
  line-height: 1.5;
  color: #333;
}

.review-images {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.review-images img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.review-time {
  font-size: 12px;
  color: #999;
  text-align: right;
}

.empty-reviews {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-reviews i {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 15px;
}

.empty-reviews p {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .review-product {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .review-image {
    flex: none;
    margin-right: 0;
  }
  
  .review-image img {
    width: 100px;
    height: 100px;
  }
}
</style>