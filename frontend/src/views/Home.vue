<template>
  <div class="home">
    <!-- 首页公告（来自后台「首页界面设置」） -->
    <div v-if="homeNotice" class="home-notice">
      {{ homeNotice }}
    </div>

    <!-- 分类导航（动态从后台拉取，文字标签展示，不再使用图片） -->
    <div class="categories">
      <h3>牛肉分类</h3>
      <div class="category-list">
        <router-link
          v-for="c in flatCategories"
          :key="c.id"
          :to="'/products?categoryId=' + c.id"
          class="category-item category-tag"
        >
          {{ c.name }}
        </router-link>
      </div>
    </div>

    <!-- 热门商品 -->
    <div class="hot-products">
      <h3>热门商品</h3>
      <div class="product-list">
        <div class="product-item" v-for="product in hotProducts" :key="product.id">
          <div class="product-item-img-wrap">
            <img v-if="product.image" :src="product.image" :alt="product.name">
            <div v-else class="product-item-img-placeholder"><span>图片暂无</span></div>
          </div>
          <div class="product-item-content">
            <h4>{{ product.name }}</h4>
            <p class="price">¥{{ product.price }}</p>
            <router-link :to="`/product/${product.id}`" class="btn">查看详情</router-link>
          </div>
        </div>
      </div>
    </div>

    <!-- 推荐商品 -->
    <div class="recommended-products">
      <h3>为您推荐</h3>
      <div class="product-list">
        <div class="product-item" v-for="product in recommendedProducts" :key="product.id">
          <div class="product-item-img-wrap">
            <img v-if="product.image" :src="product.image" :alt="product.name">
            <div v-else class="product-item-img-placeholder"><span>图片暂无</span></div>
          </div>
          <div class="product-item-content">
            <div class="product-info">
              <h4>{{ product.name || product.productName }}</h4>
              <!-- 原价 -->
              <p class="price">¥{{ product.price }}</p>
              <!-- 券后价 -->
              <p class="coupon-price" v-if="product.couponPrice">
                券后 <span class="coupon-price-num">¥{{ product.couponPrice }}</span>
              </p>
              <p class="coupon-tag" v-if="product.bestCoupon">{{ product.bestCoupon }}</p>
              <!-- 促销标签 -->
              <div class="promotion-tag" v-if="product.isPromotion">
                {{ product.promotionInfo }}
              </div>
              <!-- 推荐理由 -->
              <p class="recommendation-reason" v-if="product.reason">
                <span class="reason-label">推荐理由：</span>{{ product.reason }}
              </p>
              <!-- 推荐类型 -->
              <p class="recommendation-type" v-if="product.recommendationTypeDesc">
                <span class="type-label">推荐类型：</span>{{ product.recommendationTypeDesc }}
              </p>
            </div>
            <router-link :to="`/product/${product.id}`" class="btn">查看详情</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getHotProducts, getRecommendedProducts, getProductsByIds } from '../api/product'
import { getConfigHome } from '../api/config'
import { getCategoryTree } from '../api/category'
import { getPersonalizedRecommendations, getRecommendationReason } from '../api/smart'

function flattenCategories(tree) {
  if (!tree || !Array.isArray(tree)) return []
  const list = []
  function walk(nodes) {
    if (!nodes) return
    for (const n of nodes) {
      if (n && n.id != null) list.push({ id: n.id, name: n.name || '' })
      if (n && n.children && n.children.length) walk(n.children)
    }
  }
  walk(tree)
  return list
}

export default {
  name: 'Home',
  data() {
    return {
      homeNotice: '',
      categoryTree: [],
      hotProducts: [],
      recommendedProducts: []
    }
  },
  computed: {
    flatCategories() {
      return flattenCategories(this.categoryTree)
    }
  },
  async mounted() {
    try {
      const homeConfig = await getConfigHome().catch(() => ({}))
      const d = (homeConfig && typeof homeConfig === 'object') ? homeConfig : {}
      this.homeNotice = (d.home_notice || '').trim()

      try {
        this.categoryTree = await getCategoryTree()
      } catch (e) {
        console.warn('获取分类树失败', e)
        this.categoryTree = []
      }

      const hotResult = await getHotProducts()
      this.hotProducts = hotResult || []

      const idsStr = (d.home_recommend_ids || '').trim()
      console.log('管理员设置的推荐商品ID:', idsStr)
      if (idsStr) {
        const ids = idsStr.split(/[,，\s]+/).map(s => parseInt(s, 10)).filter(n => !isNaN(n) && n > 0)
        console.log('解析后的推荐商品ID列表:', ids)
        try {
          // 按管理设置的ID数量获取商品，不限制数量
          const list = await getProductsByIds(ids)
          console.log('根据ID获取到的商品:', list)
          this.recommendedProducts = Array.isArray(list) ? list : []
        } catch (error) {
          console.error('获取推荐商品失败:', error)
          this.recommendedProducts = []
        }
      } else {
        console.log('未设置推荐商品ID，使用智能个性化推荐算法')
        const userId = localStorage.getItem('userId') || 2
        try {
          // 使用智能个性化推荐API
          const smartRecommendedResult = await getPersonalizedRecommendations({ userId, limit: 5 })
          this.recommendedProducts = Array.isArray(smartRecommendedResult) ? smartRecommendedResult : []
          console.log('智能个性化推荐结果:', this.recommendedProducts)
        } catch (error) {
          console.error('智能个性化推荐失败，使用默认推荐:', error)
          // 回退到传统推荐
          const recommendedResult = await getRecommendedProducts({ userId })
          this.recommendedProducts = recommendedResult || []
        }
      }
    } catch (error) {
      console.error('获取商品列表失败:', error)
      // 如果API调用失败，使用默认数据
      this.hotProducts = [
        {
          id: 1,
          name: '澳洲和牛西冷',
          price: 128.00,
          image: 'https://picsum.photos/300/300?random=101'
        },
        {
          id: 2,
          name: '澳洲和牛眼肉',
          price: 158.00,
          image: 'https://picsum.photos/300/300?random=102'
        },
        {
          id: 3,
          name: '澳洲和牛菲力',
          price: 188.00,
          image: 'https://picsum.photos/300/300?random=103'
        },
        {
          id: 4,
          name: '澳洲和牛上脑',
          price: 118.00,
          image: 'https://picsum.photos/300/300?random=104'
        },
        {
          id: 5,
          name: '澳洲和牛牛腱',
          price: 88.00,
          image: 'https://picsum.photos/300/300?random=105'
        }
      ]
      this.recommendedProducts = [
        {
          id: 10,
          name: '国产黑牛菲力',
          price: 138.00,
          image: 'https://picsum.photos/300/300?random=110',
          reason: '根据您的购买历史，您可能喜欢这款产品',
          recommendationTypeDesc: '基于购买历史',
          isPromotion: true,
          promotionInfo: '限时8折'
        },
        {
          id: 9,
          name: '美国安格斯肉眼',
          price: 168.00,
          image: 'https://picsum.photos/300/300?random=109',
          reason: '这款产品近期销量很高，很受欢迎',
          recommendationTypeDesc: '基于销量',
          isPromotion: false
        },
        {
          id: 8,
          name: '日本和牛西冷',
          price: 298.00,
          image: 'https://picsum.photos/300/300?random=108',
          reason: '这款产品与您之前浏览的商品相似',
          recommendationTypeDesc: '基于浏览历史',
          isPromotion: true,
          promotionInfo: '满100减20'
        },
        {
          id: 7,
          name: '澳洲和牛牛尾',
          price: 98.00,
          image: 'https://picsum.photos/300/300?random=107',
          reason: '这款产品正在进行促销活动，性价比很高',
          recommendationTypeDesc: '基于促销活动',
          isPromotion: false
        },
        {
          id: 6,
          name: '澳洲和牛牛腩',
          price: 78.00,
          image: 'https://picsum.photos/300/300?random=106',
          reason: '这款产品的评价很好，用户满意度高',
          recommendationTypeDesc: '基于用户评价',
          isPromotion: true,
          promotionInfo: '限时特价'
        }
      ]
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px 0;
  width: 100%;
}

/* 首页公告（来自后台「首页界面设置」） */
.home-notice {
  padding: 12px 20px;
  margin-bottom: 24px;
  background: linear-gradient(90deg, rgba(231,76,60,0.1), rgba(231,76,60,0.05));
  border-left: 4px solid #e74c3c;
  border-radius: 4px;
  color: #333;
  font-size: 14px;
  line-height: 1.6;
}

.btn {
  display: inline-block;
  padding: 10px 20px;
  background-color: #e74c3c;
  color: #fff;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.btn:hover {
  background-color: #c0392b;
}

/* 分类导航 */
.categories {
  margin-bottom: 40px;
}

.categories h3 {
  font-size: 24px;
  margin-bottom: 20px;
  text-align: center;
}

.category-list {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
}

.category-item {
  text-align: center;
  margin: 10px;
}

/* 文字标签样式（不再使用图片） */
.category-item.category-tag {
  display: inline-block;
  padding: 10px 20px;
  margin: 8px;
  background: #fff;
  border: 1px solid #e74c3c;
  border-radius: 20px;
  color: #e74c3c;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.category-item.category-tag:hover {
  background: #e74c3c;
  color: #fff;
}

/* 热门商品和推荐商品 */
.hot-products,
.recommended-products {
  margin-bottom: 40px;
}

.hot-products h3,
.recommended-products h3 {
  font-size: 24px;
  margin-bottom: 20px;
  text-align: center;
}

.product-list {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  padding: 0 20px;
}

.product-item {
  flex: 0 0 calc(20% - 20px);
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  margin: 10px 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.3s;
  min-height: 380px;
}

.product-item:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

/* 固定高度图片区：有图无图都占位，保证卡片高度一致、按钮在底部 */
.product-item-img-wrap {
  width: 100%;
  height: 200px;
  min-height: 200px;
  background-color: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.product-item-img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-item-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #eee;
  color: #999;
  font-size: 14px;
}

.product-item-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-item-content .btn {
  margin-top: auto;
}

.product-item h4 {
  font-size: 16px;
  margin-bottom: 10px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-item .price {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
  margin-bottom: 4px;
}

/* 券后价 */
.coupon-price {
  font-size: 13px;
  color: #e74c3c;
  margin-bottom: 4px;
}

.coupon-price-num {
  font-weight: bold;
  font-size: 15px;
}

/* 优惠券标签 */
.coupon-tag {
  display: inline-block;
  padding: 2px 8px;
  background-color: #fff3e0;
  color: #e65100;
  font-size: 11px;
  border-radius: 3px;
  margin-bottom: 6px;
  border: 1px solid #ffe0b2;
}

.product-item .btn {
  display: block;
  text-align: center;
  margin-top: 10px;
}

.product-item-content .btn {
  margin-top: auto;
}

/* 促销标签样式 */
.promotion-tag {
  display: inline-block;
  padding: 4px 12px;
  background-color: #e74c3c;
  color: #fff;
  font-size: 12px;
  border-radius: 12px;
  margin-bottom: 10px;
  font-weight: bold;
}

/* 推荐理由样式 */
.recommendation-reason {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.reason-label {
  font-weight: bold;
  color: #333;
}

/* 推荐类型样式 */
.recommendation-type {
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
}

.type-label {
  font-weight: bold;
}

/* 商品信息容器 */
.product-item .product-info {
  margin-bottom: 15px;
  flex: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .category-list {
    flex-direction: column;
    align-items: center;
  }

  .product-list {
    flex-direction: column;
    align-items: center;
  }

  .product-item {
    width: 100%;
    max-width: 300px;
  }
}
</style>
