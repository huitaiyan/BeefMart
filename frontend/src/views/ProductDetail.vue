<template>
  <div class="product-detail">
    <!-- 商品基本信息 -->
    <div class="product-info">
      <div class="product-images">
        <img :src="imgSrc(product.image)" :alt="product.name">
      </div>
      <div class="product-details">
        <h1>{{ product.name }}</h1>
        <p class="price">¥{{ selectedSku ? selectedSku.price : product.price }}</p>
        <p class="stock">库存: {{ selectedSku ? selectedSku.stock : (hasSkus ? availableSkus[0]?.stock || 0 : product.stock || 0) }}</p>
        <p class="category">分类: {{ product.categoryName }}</p>
        
        <!-- 规格选择 -->
        <div v-if="hasSkus" class="sku-selector">
          <h3>规格选择</h3>
          <div class="sku-options">
            <div 
              v-for="sku in availableSkus" 
              :key="sku.id"
              class="sku-option"
              :class="{ 'selected': selectedSku && selectedSku.id === sku.id }"
              @click="selectSku(sku)"
            >
              <div class="sku-name">{{ sku.skuName }}</div>
              <div class="sku-price">¥{{ sku.price }}</div>
            </div>
          </div>
        </div>
        
        <div class="quantity">
          <label>数量:</label>
          <button @click="decreaseQuantity" :disabled="quantity <= 1">-</button>
          <span>{{ quantity }}</span>
          <button @click="increaseQuantity" :disabled="quantity >= availableStock">+</button>
        </div>
        <div class="action-buttons">
          <button class="btn add-to-cart" @click="handleAddToCart">加入购物车</button>
          <button class="btn buy-now" @click="handleBuyNow">立即购买</button>
          <button class="btn favorite-btn" @click="handleFavorite" :class="{ 'favorited': isFavorite }">
            {{ isFavorite ? '已收藏' : '收藏' }}
          </button>
        </div>

        <!-- 优惠券推荐 -->
        <div class="coupon-panel">
          <h3>可领优惠券</h3>
          <div v-if="productCoupons.length > 0" class="coupon-list">
            <div class="coupon-chip" v-for="c in productCoupons" :key="c.id">
              <span class="chip-main">
                <template v-if="c.type === 1">满{{ formatMoney(c.minSpend) }}减{{ formatMoney(c.amount) }}</template>
                <template v-else>{{ formatDiscount(c.discount) }}折</template>
              </span>
              <button class="chip-btn" @click="handleReceiveCoupon(c.id)">
                领取
              </button>
            </div>
          </div>
          <div v-else class="coupon-empty">暂无可领取优惠券</div>
        </div>
      </div>
    </div>

    <!-- 商品详细描述 -->
    <div class="product-description">
      <h2>商品详情</h2>
      <div class="description-content">
        <p>{{ product.description }}</p>
        <p>精选优质牛肉，肉质鲜嫩，口感极佳。我们承诺所有牛肉均来自正规渠道，经过严格的质量检测，确保食品安全。</p>
        <p>存储方式：建议冷冻保存，食用前提前解冻。</p>
        <p>烹饪建议：可根据个人口味选择煎、烤、炖等多种烹饪方式。</p>
      </div>
    </div>
    
    <!-- 溯源信息可视化 -->
    <div class="traceability-section">
      <h2>溯源信息</h2>
      <div class="traceability-content">
        <!-- 溯源信息不存在时的提示 -->
        <div v-if="!product.traceabilityInfo || product.traceabilityInfo === ''" class="traceability-empty">
          <p>暂无溯源信息</p>
        </div>
        <!-- 溯源信息存在且为JSON对象时的可视化展示 -->
        <div v-else-if="typeof traceabilityData === 'object'" class="traceability-info">
          <!-- 溯源流程时间轴 -->
          <div class="traceability-timeline">
            <!-- 养殖环节 -->
            <div class="timeline-item">
              <div class="timeline-icon">🐄</div>
              <div class="timeline-content">
                <h3>养殖环境</h3>
                <p>牧场名称：{{ traceabilityData.breedingEnvironment?.farmName || '未知' }}</p>
                <p>牧场位置：{{ traceabilityData.breedingEnvironment?.location || '未知' }}</p>
                <p>养殖方式：{{ traceabilityData.breedingEnvironment?.breedingMode || '未知' }}</p>
                <p>饲养天数：{{ traceabilityData.breedingEnvironment?.feedingDays || '未知' }}天</p>
                <p>饲料类型：{{ traceabilityData.breedingEnvironment?.food || '未知' }}</p>
                <p>水源：{{ traceabilityData.breedingEnvironment?.waterSource || '未知' }}</p>
                <p>温度：{{ traceabilityData.breedingEnvironment?.temperature || '未知' }}</p>
                <p>湿度：{{ traceabilityData.breedingEnvironment?.humidity || '未知' }}</p>
                <p>活动空间：{{ traceabilityData.breedingEnvironment?.space || '未知' }}</p>
                <p>福利标准：{{ traceabilityData.breedingEnvironment?.welfare || '未知' }}</p>
              </div>
            </div>
            <!-- 检疫环节 -->
            <div class="timeline-item">
              <div class="timeline-icon">✅</div>
              <div class="timeline-content">
                <h3>检疫证明</h3>
                <p>证书编号：{{ traceabilityData.quarantineCertificate?.certificateNo || '未知' }}</p>
                <p>签发机构：{{ traceabilityData.quarantineCertificate?.issuingAuthority || '未知' }}</p>
                <p>签发日期：{{ traceabilityData.quarantineCertificate?.issueDate || '未知' }}</p>
                <p>有效期至：{{ traceabilityData.quarantineCertificate?.validUntil || '未知' }}</p>
                <p>检疫项目：{{ traceabilityData.quarantineCertificate?.inspectionItems ? traceabilityData.quarantineCertificate.inspectionItems.join('、') : '未知' }}</p>
                <p>检疫结果：{{ traceabilityData.quarantineCertificate?.result || '未知' }}</p>
                <p>检疫员：{{ traceabilityData.quarantineCertificate?.inspector || '未知' }}</p>
              </div>
            </div>
            <!-- 屠宰环节 -->
            <div class="timeline-item">
              <div class="timeline-icon">🔪</div>
              <div class="timeline-content">
                <h3>屠宰加工</h3>
                <p>屠宰场：{{ traceabilityData.slaughterProcessing?.slaughterhouse || '未知' }}</p>
                <p>屠宰日期：{{ traceabilityData.slaughterProcessing?.slaughterDate || '未知' }}</p>
                <p>屠宰方式：{{ traceabilityData.slaughterProcessing?.slaughterMethod || '未知' }}</p>
                <p>加工标准：{{ traceabilityData.slaughterProcessing?.processingStandard || '未知' }}</p>
                <p>温度控制：{{ traceabilityData.slaughterProcessing?.temperatureControl || '未知' }}</p>
                <p>加工步骤：{{ traceabilityData.slaughterProcessing?.processingSteps ? traceabilityData.slaughterProcessing.processingSteps.join(' → ') : '未知' }}</p>
                <p>微生物检验：{{ traceabilityData.slaughterProcessing?.inspectionResults?.microbiological || '未知' }}</p>
                <p>化学检验：{{ traceabilityData.slaughterProcessing?.inspectionResults?.chemical || '未知' }}</p>
                <p>物理检验：{{ traceabilityData.slaughterProcessing?.inspectionResults?.physical || '未知' }}</p>
              </div>
            </div>
            <!-- 运输环节 -->
            <div class="timeline-item">
              <div class="timeline-icon">🚛</div>
              <div class="timeline-content">
                <h3>冷链运输</h3>
                <p>运输公司：{{ traceabilityData.coldChainTransportation?.transportCompany || '未知' }}</p>
                <p>出发日期：{{ traceabilityData.coldChainTransportation?.departureDate || '未知' }}</p>
                <p>到达日期：{{ traceabilityData.coldChainTransportation?.arrivalDate || '未知' }}</p>
                <p>运输方式：{{ traceabilityData.coldChainTransportation?.transportMode || '未知' }}</p>
                <p>温度范围：{{ traceabilityData.coldChainTransportation?.temperatureRange || '未知' }}</p>
                <p>运输编号：{{ traceabilityData.coldChainTransportation?.trackingNumber || '未知' }}</p>
                <p>运输路线：{{ traceabilityData.coldChainTransportation?.route ? traceabilityData.coldChainTransportation.route.join(' → ') : '未知' }}</p>
                <p>温度记录：{{ traceabilityData.coldChainTransportation?.temperatureRecords || '未知' }}</p>
              </div>
            </div>
            <!-- 销售环节 -->
            <div class="timeline-item">
              <div class="timeline-icon">🏪</div>
              <div class="timeline-content">
                <h3>销售终端</h3>
                <p>仓库：{{ traceabilityData.salesTerminal?.warehouse || '未知' }}</p>
                <p>存储温度：{{ traceabilityData.salesTerminal?.storageTemperature || '未知' }}</p>
                <p>保质期：{{ traceabilityData.salesTerminal?.shelfLife || '未知' }}</p>
                <p>销售日期：{{ traceabilityData.salesTerminal?.saleDate || '未知' }}</p>
                <p>质量检查：{{ traceabilityData.salesTerminal?.qualityCheck || '未知' }}</p>
              </div>
            </div>
          </div>
          
          <!-- 溯源二维码 -->
          <div class="traceability-qrcode">
            <h3>扫码溯源</h3>
            <div class="qrcode-container">
              <p>溯源码：{{ product.id }}-{{ new Date().getFullYear() }}</p>
              <div class="qrcode-placeholder">
                <!-- 实际项目中可以使用qrcode库生成二维码 -->
                <div class="qrcode-image">📱</div>
                <p>扫描二维码查看完整溯源信息</p>
              </div>
            </div>
          </div>
        </div>
        <!-- 溯源信息存在但为非JSON格式时的文本展示 -->
        <div v-else class="traceability-info">
          <div class="traceability-text">
            <pre>{{ traceabilityData }}</pre>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户评价 -->
    <div class="product-reviews">
      <h2>用户评价</h2>
      <div class="review-summary" v-if="reviewSummary">
        <span class="summary-icon">💬</span> {{ reviewSummary }}
      </div>
      <div v-if="reviewPage.records && reviewPage.records.length > 0" class="review-list">
        <div class="review-item" v-for="r in reviewPage.records" :key="r.id">
          <div class="review-meta">
            <span class="review-user">{{ r.isAnonymous ? '匿名用户' : (r.username || '用户') }}</span>
            <span class="review-time">{{ formatReviewTime(r.createTime) }}</span>
            <span class="review-stars">{{ formatStars(r.rating) }}</span>
          </div>
          <p class="review-content">{{ r.content || '' }}</p>
          <div v-if="r.imageUrls && r.imageUrls.length" class="review-images">
            <img v-for="(url, i) in r.imageUrls" :key="i" :src="imgSrc(url)" alt="评价图" @error="($event.target.style.display='none')">
          </div>
        </div>
      </div>
      <div v-else class="review-empty">暂无评价</div>
      <div v-if="reviewPage.total > reviewPageSize" class="review-pager">
        <button class="btn-sm" :disabled="reviewPageNum <= 1" @click="reviewPageNum--; fetchProductReviews()">上一页</button>
        <span>{{ reviewPageNum }} / {{ Math.ceil((reviewPage.total || 0) / reviewPageSize) }}</span>
        <button class="btn-sm" :disabled="reviewPageNum >= Math.ceil((reviewPage.total || 0) / reviewPageSize)" @click="reviewPageNum++; fetchProductReviews()">下一页</button>
      </div>
    </div>

    <!-- 相关推荐 -->
    <div class="related-products">
      <h2>相关推荐</h2>
      <div class="related-list">
        <div class="related-item" v-for="item in relatedProducts" :key="item.id">
          <img :src="imgSrc(item.image)" :alt="item.name">
          <h3>{{ item.name }}</h3>
          <p class="related-price">¥{{ item.price }}</p>
          <button @click="handleRelatedProductClick(item.id)" class="btn">查看详情</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { addToCart } from '../api/cart'
import { createOrder } from '../api/order'
import { addFavorite, checkFavorite, removeFavorite } from '../api/favorite'
import { addHistory } from '../api/history'
import { getProductDetail, getProductPage } from '../api/product'
import { getProductReviews } from '../api/review'
import { getReviewSummary } from '../api/smart'
import { getDefaultAddress } from '../api/address'
import { getAvailableCoupons, getUserCoupons, receiveCoupon } from '../api/coupon'
import eventBus from '../utils/eventBus'
import { toSafeImgSrc } from '../utils/image'

export default {
  name: 'ProductDetail',
  data() {
    return {
      product: {
        id: 1,
        name: '澳洲和牛牛排',
        price: 128.00,
        stock: 100,
        category: '牛排',
        image: 'https://picsum.photos/600/400',
        description: '澳洲和牛牛排，大理石花纹丰富，肉质鲜嫩多汁，口感极佳。',
        skus: []
      },
      quantity: 1,
      isFavorite: false,
      relatedProducts: [],
      productCoupons: [],
      receivedCouponIds: new Set(),
      reviewPage: { records: [], total: 0 },
      reviewPageNum: 1,
      reviewPageSize: 10,
      reviewSummary: '',  // 评价摘要
      selectedSku: null // 当前选中的规格
    }
  },
  computed: {
    hasSkus() {
      return this.product.skus && this.product.skus.filter(sku => sku.stock > 0).length > 0;
    },
    availableSkus() {
      return this.product.skus ? this.product.skus.filter(sku => sku.stock > 0) : [];
    },
    availableStock() {
      // 使用当前选中规格的库存，如果没有选择规格则使用商品总库存
      return this.selectedSku ? this.selectedSku.stock : this.product.stock || 0;
    },
    traceabilityData() {
      // 检查溯源信息是否存在
      if (!this.product.traceabilityInfo || this.product.traceabilityInfo === '') {
        return null;
      }
      try {
        // 尝试解析为JSON对象
        return JSON.parse(this.product.traceabilityInfo);
      } catch (error) {
        // 如果不是JSON格式，返回原始字符串
        return this.product.traceabilityInfo;
      }
    }
  },
  methods: {
    imgSrc(p) {
      return toSafeImgSrc(p)
    },
    formatMoney(v) {
      const n = Number(v)
      if (Number.isNaN(n)) return String(v ?? '')
      return n.toFixed(0)
    },
    formatStars(r) {
      const n = Math.max(0, Math.min(5, Number(r) || 0))
      return '★'.repeat(n) + '☆'.repeat(5 - n)
    },
    formatReviewTime(t) {
      if (!t) return ''
      const d = new Date(t)
      return isNaN(d.getTime()) ? '' : d.toLocaleDateString('zh-CN')
    },
    async fetchProductReviews() {
      if (!this.product || !this.product.id) return
      try {
        const res = await getProductReviews(this.product.id, this.reviewPageNum, this.reviewPageSize)
        this.reviewPage = { records: res.records || [], total: res.total || 0 }
      } catch (e) {
        console.error('获取评价失败:', e)
        this.reviewPage = { records: [], total: 0 }
      }
    },
    async fetchReviewSummary() {
      if (!this.product || !this.product.id) return
      try {
        const res = await getReviewSummary(this.product.id)
        this.reviewSummary = (res && res.summary) || ''
      } catch (e) {
        console.error('获取评价摘要失败:', e)
        this.reviewSummary = ''
      }
    },
    formatDiscount(v) {
      const n = Number(v)
      if (Number.isNaN(n) || n <= 0) return '10.0'
      return (n * 10).toFixed(1)
    },
    async fetchCouponDataForProduct() {
      try {
        const pid = this.product?.id
        const price = Number(this.product?.price || 0)

        // 如果已登录，先获取“已领取”状态，用于过滤（已领的不显示）
        const token = localStorage.getItem('token')
        if (token && token !== 'null' && token !== 'undefined') {
          try {
            const my = await getUserCoupons()
            this.receivedCouponIds = new Set((my || []).map(x => x.couponId))
          } catch (e) {
            this.receivedCouponIds = new Set()
          }
        } else {
          this.receivedCouponIds = new Set()
        }

        const coupons = await getAvailableCoupons()

        // 适用范围：全场券 or 指定当前商品券
        const applicable = (coupons || []).filter(c => {
          if (c.scopeType === 1 && c.productId) return Number(c.productId) === Number(pid)
          return true
        })

        // 过滤：已领取过的不再展示
        const notReceived = applicable.filter(c => !this.receivedCouponIds.has(c.id))

        // 按商品价格做“推荐”：
        // - 价格<=100：优先展示门槛<=50的券
        // - 价格>100：展示门槛<=商品价格的券
        const threshold = price <= 100 ? 50 : price
        const recommended = notReceived
          .filter(c => Number(c.minSpend || 0) <= threshold)
          .map(c => {
            let est = 0
            if (c.type === 1) {
              est = Number(c.amount || 0)
            } else if (c.type === 2) {
              const rate = Math.max(0, Math.min(1, Number(c.discount || 1)))
              est = price * (1 - rate)
            }
            return { ...c, _estSave: est }
          })
          .sort((a, b) => (b._estSave || 0) - (a._estSave || 0))
          .slice(0, 3)

        this.productCoupons = recommended
      } catch (e) {
        console.error('获取商品优惠券失败:', e)
        this.productCoupons = []
        this.receivedCouponIds = new Set()
      }
    },
    async handleReceiveCoupon(couponId) {
      const token = localStorage.getItem('token')
      if (!token || token === 'null' || token === 'undefined') {
        this.$message.warning('请先登录再领取优惠券')
        this.$router.push('/login')
        return
      }
      try {
        const ok = await receiveCoupon(couponId)
        if (ok) {
          this.$message.success('领取成功')
          this.receivedCouponIds.add(couponId)
          // 已领取的不再显示
          this.productCoupons = (this.productCoupons || []).filter(c => c.id !== couponId)
        } else {
          this.$message.warning('领取失败（可能已领取/已过期/已领完）')
        }
      } catch (e) {
        console.error('领取失败:', e)
        this.$message.error('领取失败，请稍后重试')
      }
    },
    decreaseQuantity() {
      if (this.quantity > 1) {
        this.quantity--
      }
    },
    increaseQuantity() {
      if (this.quantity < this.availableStock) {
        this.quantity++
      }
    },
    // 选择规格
    selectSku(sku) {
      if (sku.stock <= 0) {
        this.$message.warning('该规格暂时缺货')
        return
      }
      this.selectedSku = sku
      this.quantity = 1 // 切换规格时重置数量
    },
    isLoggedIn() {
      const token = localStorage.getItem('token')
      return token && token !== 'null' && token !== 'undefined'
    },
    async handleAddToCart() {
      if (!this.isLoggedIn()) {
        this.$message.warning('请先登录')
        this.$router.push({ path: '/login', query: { redirect: this.$route.fullPath } })
        return
      }
      if (this.hasSkus && !this.selectedSku) {
        this.$message.warning('请先选择规格')
        return
      }
      try {
        await addToCart(this.product.id, this.quantity, this.selectedSku ? this.selectedSku.id : null)
        this.$message.success('商品已成功加入购物车')
        // 触发全局事件，通知App组件更新购物车数量
        eventBus.emit('updateCartCount')
      } catch (error) {
        console.error('加入购物车失败:', error)
        this.$message.error('加入购物车失败，请稍后重试')
      }
    },
    async handleBuyNow() {
      if (!this.isLoggedIn()) {
        this.$message.warning('请先登录')
        this.$router.push({ path: '/login', query: { redirect: this.$route.fullPath } })
        return
      }
      if (this.hasSkus && !this.selectedSku) {
        this.$message.warning('请先选择规格')
        return
      }

      // 先检查是否有默认地址（独立 try，确保跳转不受异常影响）
      let defaultAddress = null
      try {
        defaultAddress = await getDefaultAddress()
      } catch (e) {
        console.error('获取默认地址失败:', e)
      }
      if (!defaultAddress || !defaultAddress.id) {
        this.$message.warning('请先添加收货地址')
        this.$router.push('/addresses')
        return
      }

      try {
        // 创建订单
        const orderData = {
          addressId: defaultAddress.id,
          items: [
            {
              productId: this.product.id,
              skuId: this.selectedSku ? this.selectedSku.id : (this.product.skus && this.product.skus.length > 0 ? this.product.skus[0].id : null),
              quantity: this.quantity
            }
          ],
          paymentMethod: 'alipay'
        }
        const order = await createOrder(orderData)
        this.$message.success('订单创建成功')
        this.$router.push(`/order/${order.id}`)
      } catch (error) {
        console.error('立即购买失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        this.$message.error('立即购买失败，请稍后重试')
      }
    },
    async fetchProductDetail(productId) {
      try {
        // 调用商品详情API
        const result = await getProductDetail(productId)
        console.log('获取到的商品详情:', result)
        console.log('商品实际库存:', result.stock)
        console.log('商品溯源信息:', result.traceabilityInfo)
        // 确保使用实际库存，不做任何修改
        this.product = result

        // 拉取该商品的优惠券推荐
        await this.fetchCouponDataForProduct()
        
        // 获取相关推荐商品
        await this.fetchRelatedProducts()

        // 获取用户评价
        this.reviewPageNum = 1
        await this.fetchProductReviews()
        // 获取评价摘要
        this.fetchReviewSummary()
      } catch (error) {
        console.error('获取商品详情失败:', error)
        this.$message.error('获取商品详情失败，请稍后重试')
      }
    },
    async fetchRelatedProducts() {
      try {
        // 获取相关推荐商品（基于当前商品分类，排除当前商品，取前3个）
        // 如果商品没有categoryId，使用空对象，让后端返回默认推荐
        const params = this.product.categoryId ? {
          page: 1, 
          size: 5, 
          categoryId: this.product.categoryId,
          sort: 'id', 
          order: 'asc'
        } : {
          page: 1, 
          size: 5, 
          sort: 'id', 
          order: 'asc'
        };
        const result = await getProductPage(params)
        // 检查result是否有records属性，因为getProductPage返回的是分页对象
        const products = result.records || result
        // 确保products是数组
        const productList = Array.isArray(products) ? products : []
        // 过滤掉当前商品，取前3个，并确保每个商品都有完整信息
        this.relatedProducts = productList
          .filter(item => item && item.id && item.id !== this.product.id)
          .slice(0, 3)
          .map(item => ({
            // 确保每个商品都有完整的信息
            id: item.id || 0,
            name: item.name || '未知商品',
            price: item.price || 0,
            image: item.image || 'https://picsum.photos/200/200',
            stock: item.stock || 0,
            categoryName: item.categoryName || '未知分类'
          }))
        
        // 如果没有相关推荐商品，使用默认数据
        if (this.relatedProducts.length === 0) {
          this.relatedProducts = [
            {
              id: 2,
              name: '澳洲和牛眼肉',
              price: 158.00,
              image: 'https://picsum.photos/200/200',
              stock: 50,
              categoryName: '牛排'
            },
            {
              id: 3,
              name: '澳洲和牛菲力',
              price: 188.00,
              image: 'https://picsum.photos/200/201',
              stock: 30,
              categoryName: '牛排'
            },
            {
              id: 4,
              name: '澳洲和牛上脑',
              price: 118.00,
              image: 'https://picsum.photos/200/202',
              stock: 40,
              categoryName: '牛排'
            }
          ]
        }
        console.log('相关推荐商品:', this.relatedProducts)
      } catch (error) {
        console.error('获取相关推荐商品失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        // 如果获取失败，使用默认数据，确保每个item都有id字段
        this.relatedProducts = [
          {
            id: 2,
            name: '澳洲和牛眼肉',
            price: 158.00,
            image: 'https://picsum.photos/200/200',
            stock: 50,
            categoryName: '牛排'
          },
          {
            id: 3,
            name: '澳洲和牛菲力',
            price: 188.00,
            image: 'https://picsum.photos/200/201',
            stock: 30,
            categoryName: '牛排'
          },
          {
            id: 4,
            name: '澳洲和牛上脑',
            price: 118.00,
            image: 'https://picsum.photos/200/202',
            stock: 40,
            categoryName: '牛排'
          }
        ]
      }
    },
    async checkFavoriteStatus() {
      try {
        const isFav = await checkFavorite(this.product.id)
        this.isFavorite = isFav
      } catch (error) {
        console.error('检查收藏状态失败:', error)
        this.isFavorite = false
      }
    },
    async handleFavorite() {
      if (!this.isLoggedIn()) {
        this.$message.warning('请先登录')
        this.$router.push({ path: '/login', query: { redirect: this.$route.fullPath } })
        return
      }
      try {
        if (this.isFavorite) {
          await removeFavorite(this.product.id)
          this.isFavorite = false
          this.$message.success('已取消收藏')
        } else {
          await addFavorite(this.product.id)
          this.isFavorite = true
          this.$message.success('收藏成功')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        this.$message.error('操作失败，请稍后重试')
      }
    },
    async recordBrowseHistory() {
      try {
        await addHistory(this.product.id)
        console.log('浏览历史记录成功')
      } catch (error) {
        console.error('记录浏览历史失败:', error)
        // 浏览历史记录失败不影响页面正常显示
      }
    },
    // 处理相关推荐商品的点击事件
    handleRelatedProductClick(productId) {
      console.log('点击了相关推荐商品，ID:', productId)
      // 使用 this.$router.push 进行路由跳转
      this.$router.push(`/product/${productId}`)
    }
  },
  watch: {
    // 同一路由组件复用时，监听参数变化并重新拉取数据
    '$route.params.id': {
      async handler(newId) {
        if (!newId) return
        await this.fetchProductDetail(newId)
        this.checkFavoriteStatus()
        this.recordBrowseHistory()
        window.scrollTo(0, 0)
      }
    }
  },
  mounted() {
    const productId = this.$route.params.id
    if (productId) {
      this.fetchProductDetail(productId).then(() => {
        // 商品详情加载完成后再检查收藏状态和记录浏览历史
        this.checkFavoriteStatus()
        this.recordBrowseHistory()
      })
    }
    
    // 页面加载完成后滚动到顶部
    window.scrollTo(0, 0)
  }
}
</script>

<style scoped>
.product-detail {
  padding: 20px 0;
}

/* 商品基本信息 */
.product-info {
  display: flex;
  gap: 40px;
  margin-bottom: 40px;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.product-images {
  flex: 1;
}

.product-images img {
  width: 100%;
  max-width: 500px;
  height: auto;
  border-radius: 8px;
}

.product-details {
  flex: 1;
  min-width: 300px;
}

.product-details h1 {
  font-size: 24px;
  margin-bottom: 15px;
  color: #333;
}

.price {
  font-size: 28px;
  color: #e74c3c;
  font-weight: bold;
  margin-bottom: 10px;
}

.stock {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.category {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
}

.quantity {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.quantity label {
  margin-right: 10px;
  font-size: 14px;
}

.quantity button {
  width: 30px;
  height: 30px;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quantity button:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.quantity button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.quantity span {
  margin: 0 15px;
  font-size: 16px;
  min-width: 40px;
  text-align: center;
}

.action-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.coupon-panel {
  margin-top: 16px;
  padding: 12px;
  border: 1px dashed #f0c0bb;
  border-radius: 8px;
  background: #fff8f7;
}

.coupon-panel h3 {
  font-size: 14px;
  margin-bottom: 10px;
  color: #333;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.coupon-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 6px;
  background: #fff;
  border: 1px solid #f2d7d4;
}

.chip-main {
  font-size: 13px;
  color: #e74c3c;
  font-weight: 600;
}

.chip-btn {
  padding: 6px 10px;
  border-radius: 6px;
  border: 1px solid #e74c3c;
  background: #e74c3c;
  color: #fff;
  cursor: pointer;
  font-size: 12px;
}

.chip-btn:disabled {
  background: #ccc;
  border-color: #ccc;
  cursor: not-allowed;
}

.coupon-empty {
  font-size: 12px;
  color: #999;
}

.btn {
  padding: 12px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  text-decoration: none;
  display: inline-block;
  text-align: center;
  flex: 1;
  min-width: 120px;
}

.add-to-cart {
  background-color: #f39c12;
  color: #fff;
}

.add-to-cart:hover {
  background-color: #e67e22;
}

.buy-now {
  background-color: #e74c3c;
  color: #fff;
}

.buy-now:hover {
  background-color: #c0392b;
}

.favorite-btn {
  background-color: #fff;
  color: #95a5a6;
  border: 1px solid #ddd;
}

.favorite-btn:hover {
  border-color: #f39c12;
  color: #f39c12;
}

.favorite-btn.favorited {
  background-color: #f39c12;
  color: #fff;
  border-color: #f39c12;
}

.favorite-btn.favorited:hover {
  background-color: #e67e22;
  border-color: #e67e22;
}

/* 商品详细描述 */
.product-description {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 40px;
}

.product-description h2 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #333;
}

.description-content p {
  font-size: 14px;
  line-height: 1.6;
  color: #666;
  margin-bottom: 10px;
}

/* 用户评价 */
.product-reviews {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 40px;
}

.product-reviews h2 { font-size: 20px; margin-bottom: 16px; color: #333; }

.review-summary {
  background: #fdf6ec;
  border-left: 3px solid #f39c12;
  padding: 10px 14px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #8b6914;
  border-radius: 0 4px 4px 0;
  line-height: 1.6;
}

.summary-icon { margin-right: 4px; }

.review-list { display: flex; flex-direction: column; gap: 16px; }

.review-item { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }

.review-item:last-child { border-bottom: none; }

.review-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; margin-bottom: 8px; font-size: 13px; color: #666; }

.review-user { font-weight: 600; color: #333; }

.review-stars { color: #f39c12; }

.review-content { font-size: 14px; line-height: 1.6; color: #444; margin: 0; }

.review-images { display: flex; gap: 8px; margin-top: 8px; flex-wrap: wrap; }

.review-images img { width: 80px; height: 80px; object-fit: cover; border-radius: 4px; }

.review-empty { color: #999; font-size: 14px; padding: 20px 0; text-align: center; }

.review-pager { display: flex; align-items: center; justify-content: center; gap: 12px; margin-top: 16px; }

.btn-sm { padding: 6px 12px; font-size: 12px; border: 1px solid #ddd; border-radius: 4px; background: #fff; cursor: pointer; }

.btn-sm:disabled { opacity: 0.5; cursor: not-allowed; }

/* 相关推荐 */
.related-products {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.related-products h2 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #333;
}

.related-list {
  display: flex;
  gap: 20px;
  overflow-x: auto;
  padding-bottom: 10px;
}

.related-item {
  min-width: 200px;
  text-align: center;
}

.related-item img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 10px;
}

.related-item h3 {
  font-size: 14px;
  margin-bottom: 8px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.related-price {
  font-size: 16px;
  color: #e74c3c;
  font-weight: bold;
  margin-bottom: 10px;
}

.related-item .btn {
  padding: 8px 16px;
  font-size: 12px;
}

/* 规格选择样式 */
.sku-selector {
  margin: 15px 0;
}

.sku-selector h3 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #333;
}

.sku-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.sku-option {
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background-color: #fff;
}

.sku-option:hover {
  border-color: #e74c3c;
}

.sku-option.selected {
  border-color: #e74c3c;
  background-color: #fff8f7;
  color: #e74c3c;
  font-weight: 600;
}

.sku-name {
  font-size: 14px;
  margin-bottom: 5px;
}

.sku-price {
  font-size: 16px;
  color: #e74c3c;
  font-weight: bold;
}

.sku-stock {
  font-size: 12px;
  color: #b00020;
  margin-top: 5px;
}

/* 非JSON格式溯源信息文本样式 */
.traceability-text {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  margin-top: 20px;
}

.traceability-text pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-info {
    flex-direction: column;
  }

  .product-images img {
    max-width: 100%;
  }

  .action-buttons {
    flex-direction: column;
  }

  .related-list {
    flex-wrap: wrap;
    justify-content: center;
  }

  .related-item {
    min-width: 150px;
  }
}
</style>