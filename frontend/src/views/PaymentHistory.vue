<template>
  <div class="payment-history-container">
    <h2>支付记录</h2>
    
    <!-- 支付记录列表 -->
    <div class="payment-list" v-if="payments.length > 0">
      <div class="payment-item" v-for="payment in payments" :key="payment.id">
        <div class="payment-header">
          <div class="payment-info">
            <h3>支付单号: {{ payment.paymentNo }}</h3>
            <p class="payment-time">{{ formatDate(payment.createTime) }}</p>
          </div>
          <div class="payment-status" :class="`status-${payment.status}`">
            {{ getStatusText(payment.status) }}
          </div>
        </div>
        <div class="payment-details">
          <div class="detail-item">
            <span class="detail-label">订单编号：</span>
            <span class="detail-value">{{ payment.orderNo }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">支付方式：</span>
            <span class="detail-value">{{ getPaymentMethodText(payment.paymentMethod) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">支付金额：</span>
            <span class="detail-value amount">¥{{ payment.amount }}</span>
          </div>
          <div class="detail-item" v-if="payment.transactionId">
            <span class="detail-label">交易编号：</span>
            <span class="detail-value">{{ payment.transactionId }}</span>
          </div>
        </div>
        <div class="payment-actions">
          <router-link :to="`/order/${payment.orderId}`" class="btn">查看订单</router-link>
        </div>
      </div>
    </div>
    
    <!-- 空支付记录提示 -->
    <div class="empty-payment" v-else>
      <img src="https://picsum.photos/200/200?text=Empty" alt="空支付记录">
      <p>暂无支付记录</p>
      <router-link to="/" class="btn">去购物</router-link>
    </div>
  </div>
</template>

<script>
// 假设我们有一个支付记录API
// import { getPaymentHistory } from '../api/payment'

export default {
  name: 'PaymentHistory',
  data() {
    return {
      payments: [
        // 模拟数据
        {
          id: 1,
          paymentNo: 'PAY202601211234567890',
          orderId: 1,
          orderNo: '202601211234567890',
          amount: 198.00,
          status: 1,
          paymentMethod: 'alipay',
          transactionId: '202601211234567890',
          createTime: '2026-01-21 12:34:56',
          updateTime: '2026-01-21 12:35:00'
        },
        {
          id: 2,
          paymentNo: 'PAY202601219876543210',
          orderId: 2,
          orderNo: '202601219876543210',
          amount: 286.00,
          status: 1,
          paymentMethod: 'alipay',
          transactionId: '202601219876543210',
          createTime: '2026-01-21 10:20:30',
          updateTime: '2026-01-21 10:21:00'
        }
      ]
    }
  },
  methods: {
    async fetchPaymentHistory() {
      try {
        // 这里应该调用支付记录API
        // const result = await getPaymentHistory()
        // this.payments = result.data
        console.log('获取支付记录')
        // 实际项目中，这里应该从API获取支付记录
      } catch (error) {
        console.error('获取支付记录失败:', error)
        this.$message.error('获取支付记录失败，请稍后重试')
      }
    },
    formatDate(dateString) {
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    getStatusText(status) {
      const statusMap = {
        0: '待支付',
        1: '支付成功',
        2: '支付失败'
      }
      return statusMap[status] || '未知状态'
    },
    getPaymentMethodText(method) {
      const methodMap = {
        'alipay': '支付宝',
        'wechat': '微信支付'
      }
      return methodMap[method] || method
    }
  },
  mounted() {
    this.fetchPaymentHistory()
  }
}
</script>

<style scoped>
.payment-history-container {
  padding: 20px 0;
}

.payment-history-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

/* 支付记录列表 */
.payment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.payment-item {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.payment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #f9f9f9;
}

.payment-info h3 {
  font-size: 16px;
  margin-bottom: 5px;
  color: #333;
}

.payment-time {
  font-size: 14px;
  color: #999;
}

.payment-status {
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
}

.status-0 {
  background-color: #f39c12;
  color: #fff;
}

.status-1 {
  background-color: #27ae60;
  color: #fff;
}

.status-2 {
  background-color: #e74c3c;
  color: #fff;
}

.payment-details {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-item {
  display: flex;
  margin-bottom: 10px;
}

.detail-item:last-child {
  margin-bottom: 0;
}

.detail-label {
  width: 100px;
  font-size: 14px;
  color: #666;
}

.detail-value {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.detail-value.amount {
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
}

.payment-actions {
  padding: 20px;
  display: flex;
  justify-content: flex-end;
}

.payment-actions .btn {
  padding: 8px 20px;
  background-color: #3498db;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.payment-actions .btn:hover {
  background-color: #2980b9;
}

/* 空支付记录提示 */
.empty-payment {
  text-align: center;
  padding: 60px 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-payment img {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-payment p {
  font-size: 16px;
  color: #999;
  margin-bottom: 20px;
}

.empty-payment .btn {
  padding: 10px 20px;
  background-color: #3498db;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  text-decoration: none;
  display: inline-block;
}

.empty-payment .btn:hover {
  background-color: #2980b9;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .payment-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .payment-status {
    margin-top: 10px;
  }

  .detail-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .detail-label {
    width: 100%;
    margin-bottom: 5px;
  }

  .payment-actions {
    justify-content: flex-start;
  }
}
</style>