<template>
  <div class="products">
    <h2>商品列表</h2>
    
    <!-- 搜索和筛选 -->
    <div class="filter-section">
      <div class="search-box">
        <input type="text" v-model="searchKeyword" placeholder="搜索商品...">
        <button @click="searchProducts">搜索</button>
      </div>
      <div class="filter-box">
        <select v-model="selectedCategoryId">
          <option :value="''">全部分类</option>
          <option v-for="c in flatCategories" :key="c.id" :value="String(c.id)">{{ c.name }}</option>
        </select>
        <select v-model="sortBy">
          <option value="">默认排序</option>
          <option value="price_asc">价格从低到高</option>
          <option value="price_desc">价格从高到低</option>
        </select>
      </div>
    </div>
    
    <!-- 商品列表 -->
    <div class="product-grid">
      <div class="product-card" v-for="product in products" :key="product.id">
        <div class="product-card-img-wrap">
          <img v-if="imgSrc(product.image)" :src="imgSrc(product.image)" :alt="product.name">
          <div v-else class="product-card-img-placeholder">
            <span class="placeholder-icon">图片暂无</span>
          </div>
        </div>
        <div class="product-info">
          <h3>{{ product.name }}</h3>
          <p class="product-price">¥{{ product.price }}</p>
          <p class="product-stock">库存: {{ product.stock }}</p>
          <router-link :to="`/product/${product.id}`" class="btn">查看详情</router-link>
        </div>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <button @click="prevPage" :disabled="currentPage === 1">上一页</button>
      <span>第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
      <button @click="nextPage" :disabled="currentPage === totalPages">下一页</button>
    </div>
  </div>
</template>

<script>
import { getProductPage } from '../api/product'
import { getCategoryTree } from '../api/category'
import { toSafeImgSrc } from '../utils/image'

// 将树形分类 flatten 为 { id, name } 列表（只取有 id 的节点）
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
  name: 'Products',
  data() {
    return {
      products: [],
      searchKeyword: '',
      selectedCategoryId: '',
      categoryTree: [],
      sortBy: '',
      currentPage: 1,
      pageSize: 6,
      totalItems: 0
    }
  },
  computed: {
    flatCategories() {
      return flattenCategories(this.categoryTree)
    },
    totalPages() {
      return Math.ceil(this.totalItems / this.pageSize)
    }
  },
  methods: {
    imgSrc(p) {
      return toSafeImgSrc(p)
    },
    async fetchProducts() {
      try {
        // 调用后端API获取商品列表
        // 处理排序参数
        let sort = ''
        let order = ''
        if (this.sortBy === 'price_asc') {
          sort = 'price'
          order = 'asc'
        } else if (this.sortBy === 'price_desc') {
          sort = 'price'
          order = 'desc'
        }
        
        const result = await getProductPage({
          page: this.currentPage,
          size: this.pageSize,
          keyword: this.searchKeyword || undefined,
          categoryId: this.selectedCategoryId ? Number(this.selectedCategoryId) : undefined,
          sort: sort,
          order: order
        })
        this.products = result.records || []
        this.totalItems = result.total || 0
      } catch (error) {
        console.error('获取商品列表失败:', error)
        // 如果API调用失败，使用默认数据
        this.products = [
          {
            id: 1,
            name: '澳洲和牛西冷',
            price: 128.00,
            stock: 100,
            part: '西冷',
            image: 'https://picsum.photos/300/300?random=101'
          },
          {
            id: 2,
            name: '澳洲和牛眼肉',
            price: 158.00,
            stock: 80,
            part: '眼肉',
            image: 'https://picsum.photos/300/300?random=102'
          },
          {
            id: 3,
            name: '澳洲和牛菲力',
            price: 188.00,
            stock: 60,
            part: '菲力',
            image: 'https://picsum.photos/300/300?random=103'
          },
          {
            id: 4,
            name: '澳洲和牛上脑',
            price: 118.00,
            stock: 90,
            part: '上脑',
            image: 'https://picsum.photos/300/300?random=104'
          },
          {
            id: 5,
            name: '澳洲和牛牛腱',
            price: 88.00,
            stock: 120,
            part: '牛腱',
            image: 'https://picsum.photos/300/300?random=105'
          },
          {
            id: 6,
            name: '澳洲和牛牛腩',
            price: 78.00,
            stock: 150,
            part: '牛腩',
            image: 'https://picsum.photos/300/300?random=106'
          },
          {
            id: 7,
            name: '澳洲和牛牛尾',
            price: 98.00,
            stock: 70,
            part: '牛尾',
            image: 'https://picsum.photos/300/300?random=107'
          },
          {
            id: 8,
            name: '日本和牛西冷',
            price: 298.00,
            stock: 40,
            part: '西冷',
            image: 'https://picsum.photos/300/300?random=108'
          }
        ]
        this.totalItems = this.products.length
      }
    },
    async searchProducts() {
      // 搜索功能
      this.currentPage = 1
      await this.fetchProducts()
    },
    async prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--
        await this.fetchProducts()
      }
    },
    async nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++
        await this.fetchProducts()
      }
    }
  },
  async mounted() {
    try {
      this.categoryTree = await getCategoryTree()
    } catch (e) {
      console.warn('获取分类树失败，使用空列表', e)
      this.categoryTree = []
    }
    // 从 URL 的 categoryId 同步
    const cid = this.$route.query.categoryId
    if (cid) this.selectedCategoryId = String(cid)
    await this.fetchProducts()
  },
  watch: {
    '$route.query.categoryId'(cid) {
      if (cid) this.selectedCategoryId = String(cid)
      else this.selectedCategoryId = ''
    },
    selectedCategoryId() {
      this.currentPage = 1
      this.fetchProducts()
    },
    // 监听排序变化，重新获取商品列表
    sortBy() {
      this.currentPage = 1
      this.fetchProducts()
    }
  }
}
</script>

<style scoped>
.products {
  padding: 20px 0;
}

h2 {
  font-size: 24px;
  margin-bottom: 20px;
  text-align: center;
}

/* 搜索和筛选 */
.filter-section {
  display: flex;
  justify-content: space-between;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.search-box {
  display: flex;
}

.search-box input {
  padding: 10px;
  width: 300px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
}

.search-box button {
  padding: 10px 20px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
}

.search-box button:hover {
  background-color: #c0392b;
}

.filter-box {
  display: flex;
  gap: 10px;
}

.filter-box select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

/* 商品列表 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.product-card {
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.3s;
  min-height: 360px;
}

.product-card:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

/* 固定高度图片区：有图无图都占位，保证卡片高度一致 */
.product-card-img-wrap {
  width: 100%;
  height: 200px;
  min-height: 200px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.product-card-img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-card-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #eee;
  color: #999;
  font-size: 14px;
}

.product-card-img-placeholder .placeholder-icon {
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 15px;
}

.product-info .btn {
  margin-top: auto;
}

.product-info h3 {
  font-size: 16px;
  margin-bottom: 10px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
  margin-bottom: 5px;
}

.product-stock {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.btn {
  display: block;
  text-align: center;
  padding: 10px;
  background-color: #e74c3c;
  color: #fff;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.btn:hover {
  background-color: #c0392b;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
}

.pagination button {
  padding: 8px 16px;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination span {
  font-size: 14px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-section {
    flex-direction: column;
    gap: 15px;
  }

  .search-box input {
    width: 100%;
  }

  .filter-box {
    flex-wrap: wrap;
  }

  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  }
}
</style>
