<template>
  <div class="orders-container">
    <h2>我的订单</h2>
    
    <!-- 订单状态筛选 -->
    <div class="order-filters">
      <button 
        class="filter-btn export-btn" 
        @click="handleExport"
      >
        导出订单
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === '' }"
        @click="handleStatusChange('')"
      >
        全部 <span class="count-badge">{{ totalOrderCount }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'pending' }"
        @click="handleStatusChange('pending')"
      >
        待付款 <span class="count-badge">{{ orderCount.pending }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'paid' }"
        @click="handleStatusChange('paid')"
      >
        待发货 <span class="count-badge">{{ orderCount.paid }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'shipped' }"
        @click="handleStatusChange('shipped')"
      >
        待收货 <span class="count-badge">{{ orderCount.shipped }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'completed' }"
        @click="handleStatusChange('completed')"
      >
        已完成 <span class="count-badge">{{ orderCount.completed }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'toReview' }"
        @click="handleStatusChange('toReview')"
      >
        待评价 <span class="count-badge">{{ orderCount.toReview }}</span>
      </button>
      <button 
        class="filter-btn" 
        :class="{ active: activeStatus === 'cancelled' }"
        @click="handleStatusChange('cancelled')"
      >
        已取消 <span class="count-badge">{{ orderCount.cancelled }}</span>
      </button>
    </div>
    
    <!-- 订单列表 -->
    <div class="order-list">
      <div 
        class="order-item" 
        v-for="order in filteredOrders" 
        :key="order.id"
      >
        <div class="order-header">
          <div class="order-info">
            <span class="order-id">订单号: {{ order.orderNo }}</span>
            <span class="order-time">下单时间: {{ order.createTime }}</span>
            <span class="payment-method">支付方式: {{ order.paymentMethod || '未支付' }}</span>
          </div>
          <div class="order-status" :class="getStatusClass(order.status)">
            {{ getStatusText(order.status) }}
          </div>
        </div>
        <div class="order-products">
          <div class="product-item" v-for="product in order.items" :key="product.id">
            <img :src="imgSrc(product.image)" :alt="product.productName">
            <div class="product-info">
              <h3>{{ product.productName }}</h3>
              <p class="product-price">¥{{ product.price }}</p>
            </div>
            <div class="product-quantity">
              x{{ product.quantity }}
            </div>
          </div>
        </div>
        <div class="order-footer">
          <div class="order-total">
            共{{ order.items?.length || 0 }}件商品，商品总价：¥{{ order.totalAmount }}，实付金额：
            <span class="total-price">¥{{ order.actualAmount }}</span>
          </div>
          <div class="order-actions">
            <button 
              v-if="order.status === 0" 
              class="btn action-btn pay-btn"
              @click="handlePay(order.id)"
            >
              立即支付
            </button>
            <button 
              v-if="order.status === 0" 
              class="btn action-btn cancel-btn"
              @click="handleCancel(order.id)"
            >
              取消订单
            </button>
            <button 
              v-if="order.status === 2" 
              class="btn action-btn confirm-btn"
              @click="handleConfirm(order.id)"
            >
              确认收货
            </button>
            <!-- 评价按钮，根据是否已评价显示不同状态 -->
            <button 
              v-if="order.status === 3" 
              class="btn action-btn review-btn"
              @click="handleReview(order)"
              :disabled="order.items && order.items.every(item => item.isReviewed)"
            >
              {{ order.items && order.items.every(item => item.isReviewed) ? '已评价' : '评价' }}
            </button>
            <!-- 删除订单按钮，只有已取消的订单才能删除 -->
            <button 
              v-if="order.status === 5" 
              class="btn action-btn delete-btn"
              @click="handleDelete(order.id)"
            >
              删除订单
            </button>
            <router-link 
              :to="`/order/${order.id}`" 
              class="btn action-btn detail-btn"
            >
              查看详情
            </router-link>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 空订单提示 -->
    <div v-if="filteredOrders.length === 0" class="empty-orders">
      <p>暂无订单</p>
      <router-link to="/products" class="btn">去购物</router-link>
    </div>
  </div>
</template>

<script>
import { getOrderList, cancelOrder, confirmReceipt, payOrder, deleteOrder, exportMyOrders } from '../api/order'
import { checkCanReview } from '../api/review'
import { getCurrentUser } from '../api/user'
import { toSafeImgSrc } from '../utils/image'

export default {
  name: 'Orders',
  data() {
    return {
      activeStatus: '',
      orders: [],
      loading: false,
      // 存储各状态的订单数量
      orderCount: {
        pending: 0,
        paid: 0,
        shipped: 0,
        toReview: 0,
        completed: 0,
        cancelled: 0
      }
    }
  },
  async mounted() {
    // 从路由参数中获取状态筛选
    const query = this.$route.query;
    if ('pending' in query) {
      this.activeStatus = 'pending';
    } else if ('paid' in query) {
      this.activeStatus = 'paid';
    } else if ('shipped' in query) {
      this.activeStatus = 'shipped';
    } else if ('completed' in query) {
      this.activeStatus = 'completed';
    }
    
    // 确保获取当前用户信息
    await this.ensureUserInfo();
    // 获取订单数据
    this.fetchOrders();
  },
  watch: {
    // 监听路由变化，当从其他页面跳转过来时，刷新订单列表
    '$route': {
      handler() {
        this.fetchOrders();
        console.log('路由变化，刷新订单列表');
      },
      immediate: false
    }
  },
  computed: {
    filteredOrders() {
      if (this.activeStatus === '') {
        return this.orders;
      }
      // 状态映射：前端字符串状态到后端数字状态
        const statusMap = {
          'pending': 0,
          'paid': 1,
          'shipped': 2,
          'completed': 4,
          'cancelled': 5
        };
        
        // 如果是待评价状态，特殊处理
        if (this.activeStatus === 'toReview') {
          return this.orders.filter(order => {
            // 只显示待评价的订单
            if (order.status === 3) {
              // 检查订单中是否有未评价的商品
              return order.items.some(item => !item.isReviewed);
            }
            return false;
          });
        }
        
        const statusValue = statusMap[this.activeStatus];
        return this.orders.filter(order => order.status === statusValue);
    },
    // 计算所有订单的数量
    totalOrderCount() {
      return this.orders.length;
    }
  },
  methods: {
    imgSrc(p) {
      return toSafeImgSrc(p)
    },
    // 将后端/前端各种格式的订单状态统一为数字(0-5)
    // 兼容：0/"0"、"pending"、"待付款"、以及后端返回的 statusText
    normalizeOrderStatus(order) {
      const raw = order?.status
      if (raw === null || raw === undefined) return raw

      // 数字或数字字符串
      const num = Number(raw)
      if (!Number.isNaN(num)) return num

      // 英文状态
      const str = String(raw).trim()
      const enMap = {
        pending: 0,
        paid: 1,
        shipped: 2,
        toReview: 3,
        completed: 4,
        cancelled: 5
      }
      if (str in enMap) return enMap[str]

      // 中文状态（兼容 statusText）
      const zh = (str || order?.statusText || '').trim()
      const zhMap = {
        待付款: 0,
        待发货: 1,
        待收货: 2,
        待评价: 3,
        已完成: 4,
        已取消: 5
      }
      return zhMap[zh] ?? raw
    },

    // 确保获取当前用户信息
    async ensureUserInfo() {
      try {
        // 如果localStorage中没有userId，获取当前用户信息
        if (!localStorage.getItem('userId')) {
          const userInfo = await getCurrentUser();
          if (userInfo) {
            localStorage.setItem('userId', userInfo.id);
            localStorage.setItem('userInfo', JSON.stringify(userInfo));
            console.log('用户信息已获取并存储:', userInfo);
          }
        }
      } catch (error) {
        console.error('获取当前用户信息失败:', error);
      }
    },
    handleStatusChange(status) {
      this.activeStatus = status;
      this.fetchOrders();
    },
    // 计算各状态的订单数量
    calculateOrderCounts() {
      // 重置所有状态的数量为0
      this.orderCount = {
        pending: 0,
        paid: 0,
        shipped: 0,
        toReview: 0,
        completed: 0,
        cancelled: 0
      };
      
      // 遍历所有订单，统计各状态的数量
      this.orders.forEach(order => {
        switch (order.status) {
          case 0: // 待付款
            this.orderCount.pending++;
            break;
          case 1: // 待发货
            this.orderCount.paid++;
            break;
          case 2: // 待收货
            this.orderCount.shipped++;
            break;
          case 3: // 待评价
            // 只统计“确实还有未评价商品”的订单，保证和筛选逻辑一致
            if (Array.isArray(order.items) && order.items.some(item => !item.isReviewed)) {
              this.orderCount.toReview++;
            }
            break;
          case 4: // 已完成
            this.orderCount.completed++;
            break;
          case 5: // 已取消
            this.orderCount.cancelled++;
            break;
          default:
            break;
        }
      });
      
      console.log('订单数量统计:', this.orderCount);
    },

    async updateReviewFlagsForOrders() {
      // 默认先标记为已评价，避免未初始化导致按钮状态异常
      this.orders.forEach(order => {
        if (Array.isArray(order.items)) {
          order.items.forEach(item => {
            if (typeof item.isReviewed === 'undefined') item.isReviewed = true
          })
        }
      })

      const toReviewOrders = this.orders.filter(o => o.status === 3 && Array.isArray(o.items) && o.items.length > 0)
      for (const order of toReviewOrders) {
        for (const item of order.items) {
          try {
            const canReview = await checkCanReview(order.id, item.id)
            // canReview=true 表示“可以评价” => 还未评价
            item.isReviewed = !canReview
          } catch (error) {
            console.error('检查评价状态失败:', error)
            // 出错时保守：认为未评价，避免被隐藏/无法评价
            item.isReviewed = false
          }
        }
      }
    },
    
    async fetchOrders() {
      try {
        this.loading = true;
        
        console.log('开始获取订单列表...');
        
        // 直接获取所有订单，不分页，确保获取所有数据
        const result = await getOrderList(1, 1000, null);
        
        console.log('获取订单列表原始结果:', result);
        
        // 如果返回的是未认证字符串，直接提示并跳转登录
        if (result === '未认证') {
          localStorage.removeItem('token')
          this.$message.error('登录状态已失效，请重新登录')
          this.$router.push('/login')
          return
        }

        // 处理不同的数据格式，确保获取到正确的订单列表
        let allOrders = [];
        if (result && typeof result === 'object') {
          if (result.records) {
            // 处理分页对象格式
            allOrders = result.records;
            console.log('从records中获取订单列表:', allOrders);
          } else if (Array.isArray(result)) {
            // 处理直接返回数组的情况
            allOrders = result;
            console.log('直接获取到订单数组:', allOrders);
          } else {
            console.error('未知的订单数据格式:', result);
          }
        } else {
          console.error('返回结果不是对象:', result);
        }
        
        this.orders = allOrders;

        // 归一化订单状态，避免 status 为字符串导致统计一直为 0
        this.orders = this.orders.map(o => ({
          ...o,
          status: this.normalizeOrderStatus(o),
          items: o.items || []
        }));

        // 始终补齐待评价订单的评价状态（否则“待评价数量”和筛选不一致）
        await this.updateReviewFlagsForOrders()

        // 计算各状态的订单数量（此时待评价计数已准确）
        this.calculateOrderCounts();
        
        console.log('最终订单列表:', this.orders);
        console.log('订单总数:', this.orders.length);
        console.log('订单数量统计:', this.orderCount);
      } catch (error) {
        console.error('获取订单列表失败:', error);
        console.error('错误详情:', error.response?.data || error.message);
        this.$message.error('获取订单列表失败，请稍后重试');
      } finally {
        this.loading = false;
      }
    },
    getStatusText(status) {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '待评价',
        4: '已完成',
        5: '已取消'
      };
      return statusMap[status] || status;
    },

    getStatusClass(status) {
      const clsMap = {
        0: 'status-pending',
        1: 'status-paid',
        2: 'status-shipped',
        3: 'status-toReview',
        4: 'status-completed',
        5: 'status-cancelled'
      }
      return clsMap[status] || ''
    },
    async handlePay(orderId) {
      try {
        // 调用支付API
        const result = await payOrder(orderId);
        if (result) {
          // 处理支付结果
          if (result.paymentUrl) {
            let paymentContent = result.paymentUrl;
            console.log('原始支付返回内容:', paymentContent);
            
            // 修复表单action中的null://协议问题
            if (paymentContent.includes('null://')) {
              console.log('修复表单action中的null://协议');
              paymentContent = paymentContent.replace('null://', 'https://');
            }
            console.log('修复后的支付内容:', paymentContent);
            
            // 创建临时容器，插入修复后的表单
            const div = document.createElement('div');
            div.innerHTML = paymentContent;
            document.body.appendChild(div);
            
            // 获取表单并直接提交
            const form = div.querySelector('form');
            if (form) {
              // 强制设置target为_blank，在新窗口打开支付页面
              form.target = '_blank';
              console.log('表单action:', form.action);
              form.submit();
              console.log('表单已提交');
            } else {
              console.error('未找到表单');
              this.$message.error('支付请求失败：未找到支付表单');
            }
            
            // 移除临时容器
            setTimeout(() => {
              document.body.removeChild(div);
            }, 100);
            
            this.$message.success('支付请求已发送，正在跳转到支付页面');
            
            // 定时检查订单状态，直到订单状态改变
            const checkInterval = setInterval(async () => {
              await this.fetchOrders();
              const updatedOrder = this.orders.find(order => order.id === orderId);
              if (updatedOrder && updatedOrder.status !== 0) {
                clearInterval(checkInterval);
                this.$message.success('支付成功，订单状态已更新');
              }
            }, 5000);
            
            // 最多检查30秒
            setTimeout(() => {
              clearInterval(checkInterval);
            }, 30000);
          } else {
            this.$message.error('支付请求失败：未返回支付链接');
          }
        } else {
          this.$message.error('支付请求失败：服务返回为空');
        }
      } catch (error) {
        console.error('支付失败:', error);
        this.$message.error('支付失败，请稍后重试');
      }
    },
    async handleCancel(orderId) {
      if (confirm('确定要取消该订单吗？')) {
        try {
          const result = await cancelOrder(orderId)
          if (result) {
            this.$message.success('订单取消成功')
            this.fetchOrders()
          } else {
            this.$message.error('订单取消失败')
          }
        } catch (error) {
          console.error('取消订单失败:', error)
          this.$message.error('取消订单失败，请稍后重试')
        }
      }
    },
    async handleConfirm(orderId) {
      if (confirm('确定已收到商品吗？')) {
        try {
          const result = await confirmReceipt(orderId)
          if (result) {
            this.$message.success('确认收货成功')
            this.fetchOrders()
          } else {
            this.$message.error('确认收货失败')
          }
        } catch (error) {
          console.error('确认收货失败:', error)
          this.$message.error('确认收货失败，请稍后重试')
        }
      }
    },
    handleReview(order) {
      // 跳转到评价页面，只传 orderId，对订单内所有商品进行评价
      if (order.items && order.items.length > 0) {
        this.$router.push({
          path: '/review',
          query: { orderId: order.id }
        });
      }
    },
    async handleDelete(orderId) {
      if (confirm('确定要删除该订单吗？')) {
        try {
          await deleteOrder(orderId);
          this.$message.success('订单删除成功');
          this.fetchOrders();
        } catch (error) {
          const msg = error?.response?.data?.message || error?.response?.data || error?.message || '删除订单失败，请稍后重试';
          this.$message.error(typeof msg === 'string' ? msg : '删除订单失败，请稍后重试');
        }
      }
    },
    async handleExport() {
      try {
        const statusMap = {
          '': null,
          'pending': 0,
          'paid': 1,
          'shipped': 2,
          'toReview': 3,
          'completed': 4,
          'cancelled': 5
        }
        const status = statusMap[this.activeStatus]
        const res = await exportMyOrders(status)
        const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '我的订单.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('导出成功')
      } catch (error) {
        console.error('导出失败:', error)
        this.$message.error('导出失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.orders-container {
  padding: 20px 0;
}

.orders-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

/* 订单状态筛选 */
.order-filters {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.filter-btn.active {
  background-color: #e74c3c;
  color: #fff;
  border-color: #e74c3c;
}

.export-btn {
  background-color: #27ae60;
  color: #fff;
  border-color: #27ae60;
}

.export-btn:hover {
  background-color: #219a52;
}

/* 订单列表 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #f9f9f9;
}

.order-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #666;
  flex-wrap: wrap;
}

.order-info .payment-method {
  font-size: 14px;
  color: #666;
}

.order-status {
  font-size: 14px;
  font-weight: bold;
}

.status-pending {
  color: #f39c12;
}

.status-paid {
  color: #3498db;
}

.status-shipped {
  color: #9b59b6;
}

.status-toReview {
  color: #3498db;
}

.status-completed {
  color: #27ae60;
}

.status-cancelled {
  color: #95a5a6;
}

.order-products {
  padding: 20px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.product-item:last-child {
  border-bottom: none;
}

.product-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.product-info {
  flex: 1;
}

.product-info h3 {
  font-size: 14px;
  margin-bottom: 8px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 14px;
  color: #666;
}

.product-quantity {
  font-size: 14px;
  color: #666;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-top: 1px solid #f0f0f0;
  background-color: #f9f9f9;
}

.order-total {
  font-size: 14px;
  color: #666;
}

.total-price {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  padding: 6px 12px;
  font-size: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.pay-btn {
  background-color: #e74c3c;
  color: #fff;
  border-color: #e74c3c;
}

.pay-btn:hover {
  background-color: #c0392b;
}

.cancel-btn {
  border-color: #95a5a6;
  color: #95a5a6;
}

.cancel-btn:hover {
  background-color: #95a5a6;
  color: #fff;
}

.confirm-btn {
  border-color: #27ae60;
  color: #27ae60;
}

.confirm-btn:hover {
  background-color: #27ae60;
  color: #fff;
}

.review-btn {
  border-color: #3498db;
  color: #3498db;
}

.review-btn:hover {
  background-color: #3498db;
  color: #fff;
}

.detail-btn {
  border-color: #95a5a6;
  color: #95a5a6;
}

.detail-btn:hover {
  background-color: #95a5a6;
  color: #fff;
}

.delete-btn {
  border-color: #e74c3c;
  color: #e74c3c;
}

.delete-btn:hover {
  background-color: #e74c3c;
  color: #fff;
}

/* 空订单提示 */
.empty-orders {
  text-align: center;
  padding: 60px 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-orders p {
  font-size: 16px;
  color: #95a5a6;
  margin-bottom: 20px;
}

.empty-orders .btn {
  padding: 10px 20px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 4px;
  text-decoration: none;
  transition: background-color 0.3s;
}

.empty-orders .btn:hover {
  background-color: #c0392b;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-filters {
    overflow-x: auto;
    padding-bottom: 10px;
  }

  .filter-btn {
    white-space: nowrap;
  }

  .order-info {
    flex-direction: column;
    gap: 5px;
    align-items: flex-start;
  }

  .product-item {
    flex-direction: column;
    align-items: flex-start;
    text-align: left;
  }

  .product-item img {
    margin-bottom: 10px;
  }

  .order-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .order-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>