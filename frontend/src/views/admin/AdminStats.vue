<template>
  <div class="page">
    <div class="header">
      <h2>详情统计</h2>
      <button class="btn" @click="fetchData">刷新</button>
    </div>

    <div v-if="loading" class="card">加载中...</div>
    <div v-else class="grid">
      <div class="card">
        <div class="label">用户总数</div>
        <div class="value">{{ stats.usersTotal }}</div>
      </div>
      <div class="card">
        <div class="label">商品总数</div>
        <div class="value">{{ stats.productsTotal }}</div>
      </div>
      <div class="card">
        <div class="label">订单总数</div>
        <div class="value">{{ stats.ordersTotal }}</div>
      </div>
      <div class="card">
        <div class="label">累计成交额</div>
        <div class="value">¥{{ formatMoney(stats.paidAmountTotal) }}</div>
      </div>

      <!-- 订单状态分布图表 -->
      <div class="card wide">
        <div class="label">订单状态分布</div>
        <div class="chart-container">
          <div ref="orderStatusChart" class="chart"></div>
        </div>
      </div>

      <!-- 订单状态数量表格 -->
      <div class="card wide">
        <div class="label">订单状态数量</div>
        <div class="table-container">
          <table class="table">
            <thead>
              <tr>
                <th>状态</th>
                <th>数量</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td>待付款</td>
                <td>{{ stats.ordersPending || 0 }}</td>
              </tr>
              <tr>
                <td>已支付/待发货</td>
                <td>{{ stats.ordersPaid || 0 }}</td>
              </tr>
              <tr>
                <td>待收货</td>
                <td>{{ stats.ordersShipped || 0 }}</td>
              </tr>
              <tr>
                <td>待评价</td>
                <td>{{ stats.ordersToReview || 0 }}</td>
              </tr>
              <tr>
                <td>已完成</td>
                <td>{{ stats.ordersCompleted || 0 }}</td>
              </tr>
              <tr>
                <td>已取消</td>
                <td>{{ stats.ordersCancelled || 0 }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { adminGetStatsOverview } from '../../api/admin'

export default {
  name: 'AdminStats',
  data() {
    return {
      loading: false,
      stats: {
        usersTotal: 0,
        productsTotal: 0,
        ordersTotal: 0,
        ordersPending: 0,
        ordersPaid: 0,
        ordersShipped: 0,
        ordersToReview: 0,
        ordersCompleted: 0,
        ordersCancelled: 0,
        paidAmountTotal: 0
      },
      orderStatusChart: null,
    }
  },
  mounted() {
    // 先获取数据，再加载 ECharts
    this.fetchData().then(() => {
      this.loadECharts()
    })
  },
  beforeUnmount() {
    // 销毁图表实例
    if (this.orderStatusChart) {
      this.orderStatusChart.dispose()
      this.orderStatusChart = null
    }
    
  },
  methods: {
    loadECharts() {
      // 通过 CDN 加载 ECharts
      if (typeof window.echarts === 'undefined') {
        const script = document.createElement('script')
        script.src = 'https://cdn.jsdelivr.net/npm/echarts@5.4.3/dist/echarts.min.js'
        script.onload = () => {
          console.log('ECharts 加载成功')
          this.initCharts()
        }
        script.onerror = () => {
          console.error('ECharts 加载失败')
        }
        document.head.appendChild(script)
      } else {
        console.log('ECharts 已加载')
        this.initCharts()
      }
    },
    initCharts() {
      // 确保 DOM 元素已渲染
      this.$nextTick(() => {
        // 初始化订单状态分布图表
        if (this.$refs.orderStatusChart) {
          console.log('初始化订单状态分布图表')
          this.orderStatusChart = window.echarts.init(this.$refs.orderStatusChart)
        }
        
        this.renderCharts()
      })
    },
    async fetchData() {
      this.loading = true
      try {
        console.log('开始获取统计数据')
        const data = await adminGetStatsOverview()
        console.log('获取到的统计数据:', data)
        this.stats = data || this.stats
      } catch (e) {
        console.error('获取数据失败:', e)
      } finally {
        this.loading = false
      }
    },
    renderCharts() {
      if (typeof window.echarts === 'undefined') {
        console.log('ECharts 未加载，无法渲染图表')
        return
      }
      
      console.log('开始渲染图表')
      // 渲染订单状态分布图表
      this.renderOrderStatusChart()
    },
    renderOrderStatusChart() {
      if (!this.orderStatusChart) {
        console.log('订单状态分布图表实例不存在')
        return
      }
      
      console.log('渲染订单状态分布图表')
      
      // 确保数据存在
      const orderStatusData = [
        { value: this.stats.ordersPending || 0, name: '待付款' },
        { value: this.stats.ordersPaid || 0, name: '已支付/待发货' },
        { value: this.stats.ordersShipped || 0, name: '待收货' },
        { value: this.stats.ordersToReview || 0, name: '待评价' },
        { value: this.stats.ordersCompleted || 0, name: '已完成' },
        { value: this.stats.ordersCancelled || 0, name: '已取消' }
      ]
      
      console.log('订单状态数据:', orderStatusData)
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'horizontal',
          bottom: '0%',
          left: 'center'
        },
        series: [
          {
            name: '订单状态',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '18',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: orderStatusData
          }
        ]
      }
      
      try {
        this.orderStatusChart.setOption(option)
        console.log('订单状态分布图表渲染成功')
      } catch (error) {
        console.error('渲染订单状态分布图表失败:', error)
      }
    },
    formatMoney(v) {
      const n = Number(v)
      if (Number.isNaN(n)) return '0.00'
      return n.toFixed(2)
    }
  }
}
</script>

<style scoped>
.page {
  padding: 6px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.btn {
  border: 1px solid #e74c3c;
  background: #e74c3c;
  color: #fff;
  border-radius: 8px;
  padding: 8px 12px;
  cursor: pointer;
}
.grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 12px;
}
.wide {
  grid-column: span 4;
}
.label {
  color: #999;
  font-size: 12px;
}
.value {
  margin-top: 8px;
  font-size: 20px;
  font-weight: 800;
  color: #333;
}
.rows {
  margin-top: 10px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}
.row {
  background: #fafafa;
  border-radius: 8px;
  padding: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  margin-top: 10px;
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

@media (max-width: 768px) {
  .grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  
  .wide {
    grid-column: span 2;
  }
  
  .chart-container {
    height: 250px;
  }
}

@media (max-width: 480px) {
  .grid {
    grid-template-columns: 1fr;
  }
  
  .wide {
    grid-column: span 1;
  }
  
  .chart-container {
    height: 200px;
  }
  
  .table-container {
    overflow-x: auto;
  }
  
  .table {
    font-size: 12px;
  }
  
  .table th,
  .table td {
    padding: 8px;
  }
}

/* 订单状态数量表格样式 */
.table-container {
  margin-top: 10px;
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.table th,
.table td {
  padding: 10px 8px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
}

.table tr:hover {
  background-color: #f8f9fa;
}

.text-center {
  text-align: center;
  padding: 20px;
  color: #999;
}
</style>

