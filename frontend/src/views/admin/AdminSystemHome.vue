<template>
  <div class="page">
    <h2>首页界面设置</h2>
    <div class="card">
      <div class="form">
        <div class="row">
          <label>首页公告</label>
          <textarea v-model="form.home_notice" rows="3" placeholder="选填，首页顶部可展示"></textarea>
        </div>
        <div class="row">
          <label>推荐商品ID</label>
          <input v-model="form.home_recommend_ids" type="text" placeholder="逗号分隔，如：1,2,3">
          <span class="hint">首页「热门/精选」区按此ID列表取商品</span>
        </div>
        <div class="actions">
          <button class="btn" :disabled="saving" @click="load">刷新</button>
          <button class="btn btn-primary" :disabled="saving" @click="save">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getConfigHome, putConfigHome } from '../../api/admin'

const EMPTY = {
  home_notice: '',
  home_recommend_ids: ''
}

export default {
  name: 'AdminSystemHome',
  data() {
    return {
      form: { ...EMPTY },
      saving: false
    }
  },
  mounted() {
    this.load()
  },
  methods: {
    async load() {
      try {
        const res = await getConfigHome()
        const d = res && res.data ? res.data : res
        if (d && typeof d === 'object') {
          this.form = { ...EMPTY, ...d }
        }
      } catch (e) {
        console.error(e)
        this.$message.error('加载失败')
      }
    },
    async save() {
      this.saving = true
      try {
        await putConfigHome({ ...this.form })
        this.$message.success('保存成功')
      } catch (e) {
        this.$message.error(e.response?.data?.message || e.message || '保存失败')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.card { margin-top: 12px; background:#fff; border:1px solid #eee; border-radius:10px; padding: 16px; }
.tip { color:#666; font-size: 13px; margin-bottom: 16px; }
.tip code { background:#f5f5f5; padding: 2px 6px; border-radius: 4px; }
.form .row { margin-bottom: 14px; }
.form label { display: block; margin-bottom: 6px; font-size: 13px; color:#333; }
.form input[type="text"], .form textarea { width: 100%; max-width: 560px; padding: 8px 10px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; }
.form textarea { resize: vertical; }
.hint { display: block; font-size: 12px; color:#999; margin-top: 4px; }
.actions { display: flex; gap: 10px; margin-top: 20px; }
.btn { padding: 8px 16px; border: 1px solid #ddd; background:#fff; border-radius: 6px; cursor: pointer; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-primary { background:#e74c3c; color:#fff; border-color:#e74c3c; }
</style>
