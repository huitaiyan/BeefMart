<template>
  <div class="page">
    <h2>优惠券管理</h2>
    <div class="card">
      <div class="actions">
        <button class="btn btn-primary" @click="openAdd">新增优惠券</button>
        <button class="btn" @click="load">刷新</button>
      </div>
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>适用范围</th>
            <th>适用商品</th>
            <th>类型</th>
            <th>面额/折扣</th>
            <th>门槛</th>
            <th>发行量</th>
            <th>已领</th>
            <th>开始</th>
            <th>结束</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in list" :key="c.id">
            <td>{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td>{{ c.scopeType === 1 ? '商品券' : '全场券' }}</td>
            <td>{{ c.scopeType === 1 ? (productMap[c.productId] || c.productId || '-') : '-' }}</td>
            <td>{{ c.type === 1 ? '满减' : '折扣' }}</td>
            <td>{{ c.type === 1 ? ('¥' + (c.amount || 0)) : ((c.discount || 0) * 10 + '折') }}</td>
            <td>¥{{ c.minSpend || 0 }}</td>
            <td>{{ c.totalCount }}</td>
            <td>{{ c.receivedCount }}</td>
            <td>{{ formatTime(c.startTime) }}</td>
            <td>{{ formatTime(c.endTime) }}</td>
            <td>{{ c.status === 1 ? '启用' : '停用' }}</td>
            <td>
              <button class="btn-link" @click="toggleStatus(c)">{{ c.status === 1 ? '停用' : '启用' }}</button>
              <button class="btn-link danger" @click="del(c.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="list.length === 0" class="empty">暂无优惠券</p>
    </div>

    <el-dialog v-model="showForm" title="新增优惠券" width="520px" @close="closeForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="如：满100减20" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type">
            <el-option :value="1" label="满减" />
            <el-option :value="2" label="折扣" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 1" label="减免金额" required>
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item v-if="form.type === 2" label="折扣" required>
          <el-input-number v-model="form.discount" :min="0.1" :max="1" :step="0.1" :precision="2" placeholder="如0.9表示9折" />
        </el-form-item>
        <el-form-item label="最低消费" required>
          <el-input-number v-model="form.minSpend" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="发行量">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择开始时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择结束时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="领取后有效天">
          <el-input-number v-model="form.validDays" :min="0" placeholder="空则按结束时间" />
        </el-form-item>
        <el-form-item label="适用范围" required>
          <el-select v-model="form.scopeType" placeholder="选择适用范围" style="width:100%" @change="onScopeTypeChange">
            <el-option :value="0" label="全场券（所有商品可用）" />
            <el-option :value="1" label="商品券（仅指定商品可用）" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.scopeType === 1" label="适用商品" required>
          <el-select v-model="form.productId" placeholder="选择适用商品" filterable style="width:100%" clearable>
            <el-option v-for="p in productList" :key="p.id" :value="p.id" :label="(p.name || p.productName || '') + (p.part ? ' - ' + p.part : '')" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option :value="0" label="停用" />
            <el-option :value="1" label="启用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeForm">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { adminCouponList, adminCouponCreate, adminCouponDelete, adminCouponUpdateStatus, adminProductPage } from '../../api/admin'

const emptyForm = () => ({
  name: '',
  type: 1,
  amount: null,
  discount: 0.9,
  minSpend: 0,
  totalCount: 999999,
  startTime: '',
  endTime: '',
  validDays: null,
  scopeType: 0,
  productId: null,
  status: 1
})

export default {
  name: 'AdminCoupons',
  data() {
    return {
      list: [],
      showForm: false,
      form: emptyForm(),
      saving: false,
      productList: [],
      productMap: {}
    }
  },
  mounted() {
    this.load()
    this.loadProducts()
  },
  methods: {
    formatTime(t) {
      if (!t) return '-'
      const s = String(t)
      if (s.length >= 19) return s.slice(0, 16).replace('T', ' ')
      return s
    },
    async load() {
      try {
        const res = await adminCouponList()
        this.list = Array.isArray(res) ? res : (res?.data || [])
        if (this.list.some(c => c.scopeType === 1 && c.productId) && Object.keys(this.productMap).length === 0) {
          this.loadProducts()
        }
      } catch (e) {
        this.$message.error('加载失败')
        this.list = []
      }
    },
    async loadProducts() {
      try {
        const res = await adminProductPage({ page: 1, size: 500, sort: 'id', order: 'asc' })
        const records = res?.records || []
        this.productList = records
        this.productMap = {}
        records.forEach(p => {
          const name = p.name || p.productName || ('商品#' + p.id)
          this.productMap[p.id] = name + (p.part ? ' (' + p.part + ')' : '')
        })
      } catch (e) {
        this.productList = []
        this.productMap = {}
      }
    },
    onScopeTypeChange(val) {
      if (val === 0) this.form.productId = null
    },
    openAdd() {
      this.form = emptyForm()
      if (this.productList.length === 0) this.loadProducts()
      this.showForm = true
    },
    closeForm() {
      this.showForm = false
    },
    async submit() {
      if (!this.form.name || this.form.minSpend == null) {
        this.$message.error('请填写名称和最低消费')
        return
      }
      if (this.form.type === 1 && (this.form.amount == null || this.form.amount < 0)) {
        this.$message.error('满减券请填写减免金额')
        return
      }
      if (this.form.type === 2 && (this.form.discount == null || this.form.discount <= 0 || this.form.discount > 1)) {
        this.$message.error('折扣券请填写0-1之间的折扣，如0.9表示9折')
        return
      }
      if (!this.form.startTime || !this.form.endTime) {
        this.$message.error('请选择开始和结束时间')
        return
      }
      if (this.form.scopeType === 1 && (this.form.productId == null || this.form.productId === '')) {
        this.$message.error('商品券请选择适用商品')
        return
      }
      this.saving = true
      try {
        const body = {
          name: this.form.name,
          type: this.form.type,
          amount: this.form.type === 1 ? (this.form.amount || 0) : null,
          discount: this.form.type === 2 ? (this.form.discount || 0.9) : null,
          minSpend: this.form.minSpend ?? 0,
          totalCount: this.form.totalCount ?? 999999,
          startTime: this.form.startTime,
          endTime: this.form.endTime,
          validDays: this.form.validDays || null,
          scopeType: this.form.scopeType ?? 0,
          productId: this.form.scopeType === 1 ? (this.form.productId ?? null) : null,
          status: this.form.status ?? 1
        }
        await adminCouponCreate(body)
        this.$message.success('新增成功')
        this.closeForm()
        this.load()
      } catch (e) {
        this.$message.error(e?.response?.data?.message || e?.message || '新增失败')
      } finally {
        this.saving = false
      }
    },
    async toggleStatus(c) {
      const nextStatus = c.status === 1 ? 0 : 1
      const action = nextStatus === 1 ? '启用' : '停用'
      try {
        await adminCouponUpdateStatus(c.id, nextStatus)
        this.$message.success('已' + action)
        this.load()
      } catch (e) {
        this.$message.error(e?.response?.data?.message || e?.message || action + '失败')
      }
    },
    async del(id) {
      if (!confirm('确定删除该优惠券？')) return
      try {
        await adminCouponDelete(id)
        this.$message.success('已删除')
        this.load()
      } catch (e) {
        this.$message.error('删除失败')
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.card { margin-top: 12px; background:#fff; border:1px solid #eee; border-radius:10px; padding: 16px; }
.actions { display: flex; gap: 10px; margin-bottom: 16px; }
.btn { padding: 8px 16px; border: 1px solid #ddd; background:#fff; border-radius: 6px; cursor: pointer; }
.btn-primary { background:#e74c3c; color:#fff; border-color:#e74c3c; }
.table { width: 100%; border-collapse: collapse; }
.table th, .table td { padding: 8px 10px; text-align: left; border-bottom: 1px solid #eee; font-size: 13px; }
.table th { background: #f9f9f9; }
.btn-link { background: none; border: none; color: #e74c3c; cursor: pointer; font-size: 13px; }
.btn-link.danger { color: #dc3545; }
.empty { color: #999; font-size: 13px; margin-top: 12px; }
</style>
