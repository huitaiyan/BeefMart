<template>
  <div class="page">
    <h2>订单管理</h2>
    <div class="card">
      <div class="filters">
        <input v-model.trim="keyword" type="text" placeholder="按订单号或用户名模糊查找" class="search-input" @keyup.enter="fetchList" />
        <template v-if="!isMerchant">
          <select v-model="filterStatus" @change="fetchList">
            <option :value="null">全部状态</option>
            <option :value="1">待发货</option>
            <option :value="2">待收货</option>
            <option :value="3">待评价</option>
            <option :value="4">已完成</option>
            <option :value="5">已取消</option>
          </select>
        </template>
        <span v-else class="filter-label">仅显示待发货订单</span>
        <button class="btn" @click="fetchList">查询</button>
        <button class="btn btn-export" @click="handleExport">导出订单</button>
      </div>
      <table class="table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户</th>
            <th>实付金额</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="o in list" :key="o.id">
            <td>{{ o.orderNo }}</td>
            <td>{{ o.username || '-' }}</td>
            <td>¥{{ (o.actualAmount || 0).toFixed(2) }}</td>
            <td>{{ o.statusText || '-' }}</td>
            <td>{{ formatTime(o.createTime) }}</td>
            <td>
              <button v-if="o.status === 1 && isMerchant" class="btn btn-sm btn-ship" @click="openShip(o)">发货</button>
              <span v-else class="muted">{{ o.status === 1 && !isMerchant ? '仅商家可发货' : '-' }}</span>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="list.length === 0 && !loading" class="empty">暂无订单</div>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-if="total > size" class="pager">
        <button :disabled="page <= 1" @click="page--; fetchList()">上一页</button>
        <span>{{ page }} / {{ Math.ceil(total / size) || 1 }}</span>
        <button :disabled="page >= Math.ceil(total / size)" @click="page++; fetchList()">下一页</button>
      </div>
    </div>

    <!-- 发货弹窗 -->
    <div v-if="shipVisible" class="modal" @click.self="shipVisible = false">
      <div class="modal-content">
        <h3>发货</h3>
        <p class="muted">订单号：{{ shipOrder && shipOrder.orderNo }}</p>
        <div class="form">
          <div class="row">
            <label>快递公司 <span class="req">*</span></label>
            <select v-model="shipForm.logisticsCompany">
              <option value="">请选择</option>
              <option v-for="c in expressCompanies" :key="c" :value="c">{{ c }}</option>
            </select>
          </div>
          <div class="row">
            <label>运单号</label>
            <input v-model="shipForm.logisticsNo" type="text" placeholder="选填，不填将按当前时间自动生成">
          </div>
          <div class="row">
            <label>快递站/网点</label>
            <input v-model="shipForm.expressStation" type="text" placeholder="选填">
          </div>
          <div class="row">
            <label>发货人姓名</label>
            <input v-model="shipForm.shipperName" type="text" placeholder="选填">
          </div>
          <div class="row">
            <label>发货人电话</label>
            <input v-model="shipForm.shipperPhone" type="text" placeholder="选填">
          </div>
          <div class="row">
            <label>发货人地址</label>
            <input v-model="shipForm.shipperAddress" type="text" placeholder="选填">
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="shipVisible = false">取消</button>
          <button class="btn" :disabled="shipSubmitting" @click="submitShip">确定发货</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getAdminOrderList, shipOrder, exportAdminOrders } from '../../api/order'
import { getCurrentUser } from '../../api/user'

const EXPRESS = ['顺丰速运', '韵达快递', '中通快递', '圆通速递', '申通快递', 'EMS', '德邦快递', '其他']

export default {
  name: 'AdminOrders',
  data() {
    return {
      list: [],
      total: 0,
      page: 1,
      size: 10,
      loading: false,
      keyword: '',
      filterStatus: 1,
      shipVisible: false,
      shipOrder: null,
      shipForm: {
        logisticsCompany: '',
        logisticsNo: '',
        expressStation: '',
        shipperName: '',
        shipperPhone: '',
        shipperAddress: ''
      },
      shipSubmitting: false,
      expressCompanies: EXPRESS,
      isMerchant: false
    }
  },
  mounted() {
    this.loadRole()
    this.fetchList()
  },
  watch: {
    isMerchant(val) {
      if (val) this.filterStatus = 1
    }
  },
  methods: {
    async loadRole() {
      try {
        const me = await getCurrentUser()
        const r = (me && me.role != null) ? me.role : (me && me.data && me.data.role != null) ? me.data.role : 0
        this.isMerchant = Number(r) === 2
      } catch (_) {
        this.isMerchant = false
      }
    },
    formatTime(t) {
      if (!t) return '-'
      const d = new Date(t)
      return isNaN(d.getTime()) ? '-' : d.toLocaleString('zh-CN')
    },
    async fetchList() {
      this.loading = true
      try {
        const status = this.isMerchant ? 1 : this.filterStatus
        const params = { page: this.page, size: this.size, status }
        if (this.keyword) params.keyword = this.keyword
        const res = await getAdminOrderList(params)
        this.list = res.records || []
        this.total = res.total || 0
      } catch (e) {
        console.error(e)
        this.$message.error('获取订单列表失败')
        this.list = []
      } finally {
        this.loading = false
      }
    },
    openShip(o) {
      this.shipOrder = o
      this.shipForm = {
        logisticsCompany: '',
        logisticsNo: '',
        expressStation: '',
        shipperName: '',
        shipperPhone: '',
        shipperAddress: ''
      }
      this.shipVisible = true
    },
    async submitShip() {
      if (!this.shipForm.logisticsCompany) {
        this.$message.warning('请选择快递公司')
        return
      }
      this.shipSubmitting = true
      try {
        await shipOrder(this.shipOrder.id, {
          logisticsCompany: this.shipForm.logisticsCompany,
          logisticsNo: (this.shipForm.logisticsNo || '').trim() || undefined,
          expressStation: this.shipForm.expressStation || undefined,
          shipperName: this.shipForm.shipperName || undefined,
          shipperPhone: this.shipForm.shipperPhone || undefined,
          shipperAddress: this.shipForm.shipperAddress || undefined
        })
        this.$message.success('发货成功')
        this.shipVisible = false
        this.fetchList()
      } catch (e) {
        this.$message.error(e.response?.data?.message || e.message || '发货失败')
      } finally {
        this.shipSubmitting = false
      }
    },
    async handleExport() {
      try {
        const status = this.isMerchant ? 1 : this.filterStatus
        const res = await exportAdminOrders(status, this.keyword || undefined)
        const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '订单列表.xlsx'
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
.page { padding: 6px; }
.card { margin-top: 12px; background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.filters { display: flex; gap: 10px; margin-bottom: 12px; align-items: center; flex-wrap: wrap; }
.search-input { padding: 6px 10px; border: 1px solid #ddd; border-radius: 6px; min-width: 180px; }
.filters select { padding: 6px 10px; border: 1px solid #ddd; border-radius: 6px; }
.filter-label { font-size: 13px; color: #666; }
.table { width: 100%; border-collapse: collapse; font-size: 13px; }
.table th, .table td { border-bottom: 1px solid #f0f0f0; padding: 10px 8px; text-align: left; }
.table th { color: #666; font-weight: 600; }
.btn { padding: 8px 14px; border: 1px solid #e74c3c; background: #e74c3c; color: #fff; border-radius: 6px; cursor: pointer; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-secondary { background: #fff; color: #e74c3c; }
.btn-sm { padding: 6px 10px; font-size: 12px; }
.btn-ship { background: #27ae60; border-color: #27ae60; }
.btn-export { background: #3498db; border-color: #3498db; }
.btn-export:hover { background: #2980b9; }
.muted { color: #999; font-size: 12px; }
.empty, .loading { text-align: center; padding: 24px; color: #999; }

.modal { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-content { background: #fff; border-radius: 10px; padding: 20px; min-width: 380px; max-width: 96vw; }
.modal-content h3 { margin: 0 0 12px; font-size: 16px; }
.form .row { margin-bottom: 12px; }
.form label { display: block; margin-bottom: 4px; font-size: 13px; color: #333; }
.form .req { color: #e74c3c; }
.form input, .form select { width: 100%; padding: 8px 10px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
</style>
