<template>
  <div class="page">
    <div class="header">
      <h2>牛肉分类</h2>
      <div class="actions">
        <button class="btn btn-secondary" @click="openCreate">新增分类</button>
        <button class="btn" @click="fetchData">刷新</button>
      </div>
    </div>

    <div v-if="loading" class="card">加载中...</div>

    <div v-else class="card">
      <div class="tree">
        <div v-for="c in categories" :key="c.id" class="node">
          <div class="node-row">
            <div class="name">{{ c.name }} <span class="meta">#{{ c.id }}</span></div>
            <div class="ops">
              <button class="link" @click="openEdit(c)">编辑</button>
              <button class="link danger" @click="remove(c)">删除</button>
            </div>
          </div>
          <div v-if="c.children && c.children.length" class="children">
            <div v-for="cc in c.children" :key="cc.id" class="node child">
              <div class="node-row">
                <div class="name">{{ cc.name }} <span class="meta">#{{ cc.id }}</span></div>
                <div class="ops">
                  <button class="link" @click="openEdit(cc)">编辑</button>
                  <button class="link danger" @click="remove(cc)">删除</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showForm" class="modal-mask" @click.self="closeForm">
      <div class="modal">
        <h3>{{ form.id ? '编辑分类' : '新增分类' }}</h3>
        <div class="form">
          <label>名称</label>
          <input class="input" v-model="form.name" />
          <label>排序</label>
          <input class="input" v-model.number="form.sort" />
        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeForm">取消</button>
          <button class="btn" @click="save">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getCategoryTree, adminAddCategory, adminUpdateCategory, adminDeleteCategory } from '../../api/admin'

export default {
  name: 'AdminCategories',
  data() {
    return {
      loading: false,
      categories: [],
      showForm: false,
      form: { id: null, name: '', sort: 0 }
    }
  },
  mounted() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const tree = await getCategoryTree()
        this.categories = Array.isArray(tree) ? tree : []
      } catch (e) {
        console.error(e)
        this.categories = []
      } finally {
        this.loading = false
      }
    },
    openCreate() {
      this.form = { id: null, name: '', sort: 0 }
      this.showForm = true
    },
    openEdit(c) {
      this.form = {
        id: c.id,
        name: c.name || '',
        sort: c.sort == null ? 0 : Number(c.sort)
      }
      this.showForm = true
    },
    closeForm() {
      this.showForm = false
    },
    async save() {
      try {
        const payload = { ...this.form }
        if (payload.id) {
          await adminUpdateCategory(payload)
        } else {
          await adminAddCategory(payload)
        }
        this.showForm = false
        this.fetchData()
      } catch (e) {
        console.error(e)
      }
    },
    async remove(c) {
      if (!c?.id) return
      if (!confirm('确定删除该分类吗？')) return
      try {
        await adminDeleteCategory(c.id)
        this.fetchData()
      } catch (e) {
        console.error(e)
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom: 12px; }
.actions { display:flex; gap: 8px; align-items:center; }
.btn { border:1px solid #e74c3c; background:#e74c3c; color:#fff; border-radius: 8px; padding: 8px 12px; cursor:pointer; }
.btn-secondary { background:#fff; color:#e74c3c; }
.card { background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.tree { display:flex; flex-direction: column; gap: 10px; }
.node { border: 1px solid #f0f0f0; border-radius: 10px; padding: 10px; }
.node-row { display:flex; justify-content: space-between; align-items:center; }
.name { font-weight: 700; color:#333; }
.meta { color:#999; font-weight: 400; font-size: 12px; margin-left: 6px; }
.children { margin-top: 10px; padding-left: 14px; display:flex; flex-direction: column; gap: 8px; }
.child { background: #fafafa; }
.ops {}
.link { border:none; background:transparent; color:#e74c3c; cursor:pointer; margin-right: 8px; }
.danger { color:#b00020; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.35); display:flex; align-items:center; justify-content:center; z-index: 2000; }
.modal { width: 520px; background:#fff; border-radius: 12px; padding: 14px; }
.form { display:grid; grid-template-columns: 1fr; gap: 8px; margin-top: 10px; }
.input { border:1px solid #ddd; border-radius: 8px; padding: 8px 10px; }
.footer { display:flex; justify-content:flex-end; gap: 10px; margin-top: 12px; }
</style>

