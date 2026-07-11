<template>
  <div class="page">
    <h2>已注销用户</h2>
    <p class="desc">已注销用户不可登录，此处仅用于查阅记录。</p>

    <div class="card">
      <div class="filters">
        <input class="input" v-model="keyword" placeholder="搜索用户名/姓名/手机号/邮箱" @keyup.enter="doSearch" />
        <button class="btn" @click="doSearch">搜索</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <table v-else class="table">
        <thead>
          <tr><th>ID</th><th>用户名</th><th>姓名</th><th>手机号</th><th>角色</th><th>注销时间</th></tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td>{{ u.id }}</td>
            <td>{{ u.username }}</td>
            <td>{{ u.name || '-' }}</td>
            <td>{{ maskPhone(u.phone) }}</td>
            <td>{{ u.role === 1 ? '管理员' : '用户' }}</td>
            <td>{{ u.updateTime || '-' }}</td>
          </tr>
        </tbody>
      </table>

      <div v-if="!loading && users.length === 0" class="empty">暂无已注销用户</div>

      <div class="pager" v-if="total > size">
        <button :disabled="page <= 1" @click="page--; fetchData()">上一页</button>
        <span>{{ page }} / {{ Math.ceil(total / size) || 1 }}</span>
        <button :disabled="page >= Math.ceil(total / size)" @click="page++; fetchData()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script>
import { adminUserPage } from '../../api/admin'

export default {
  name: 'AdminUserDelete',
  data() {
    return { keyword: '', users: [], total: 0, page: 1, size: 10, loading: false }
  },
  mounted() { this.fetchData() },
  methods: {
    maskPhone(p) { if (!p || p.length < 7) return p; return p.substring(0, 3) + '****' + p.substring(7) },
    async fetchData() {
      this.loading = true
      try {
        const res = await adminUserPage({ page: this.page, size: this.size, keyword: this.keyword || undefined, cancelledOnly: true })
        this.users = res?.records || []
        this.total = res?.total || 0
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    doSearch() { this.page = 1; this.fetchData() }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.desc { color: #666; font-size: 13px; margin-bottom: 12px; }
.card { background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.filters { display: flex; gap: 10px; margin-bottom: 12px; }
.input { padding: 6px 10px; border:1px solid #ddd; border-radius:6px; min-width:180px; }
.table { width:100%; border-collapse:collapse; font-size:13px; }
.table th, .table td { border-bottom:1px solid #f0f0f0; padding:10px 8px; text-align:left; }
.empty, .loading { text-align:center; padding:30px; color:#999; }
.pager { display:flex; justify-content:center; gap:12px; margin-top:12px; align-items:center; font-size:13px; }
.btn { padding:8px 18px; border:none; border-radius:6px; cursor:pointer; font-size:13px; background:#e74c3c; color:#fff; }
</style>
