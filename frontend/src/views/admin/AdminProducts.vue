<template>
  <div class="page">
    <div class="header">
      <h2>牛肉信息录入/修改/删除</h2>
      <div class="actions">
        <input class="input" v-model="keyword" placeholder="搜索商品名/关键词" />
        <button class="btn" @click="doSearch">搜索</button>
        <button class="btn btn-secondary" @click="openCreate">新增商品</button>
      </div>
    </div>

    <div v-if="loading" class="card">加载中...</div>

    <div v-else class="card">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>图片</th>
            <th>名称</th>
            <th>价格</th>
            <th>库存</th>
            <th>部位</th>
            <th>等级</th>
            <th>状态</th>
            <th style="width: 260px;">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in products" :key="p.id">
            <td>{{ p.id }}</td>
            <td>
              <img class="thumb" :src="p.image" alt="" />
            </td>
            <td>{{ p.name }}</td>
            <td>¥{{ p.price }}</td>
            <td>{{ p.stock }}</td>
            <td>{{ p.part }}</td>
            <td>{{ p.grade }}</td>
            <td>
              <span class="tag" :class="p.status === 1 ? 'tag-up' : 'tag-down'">
                {{ p.status === 1 ? '上架' : '下架' }}
              </span>
            </td>
            <td>
              <button class="link" @click="openEdit(p)">编辑</button>
              <button class="link" @click="toggleStatus(p)">{{ p.status === 1 ? '下架' : '上架' }}</button>
              <button class="link danger" @click="remove(p)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pager">
        <button class="btn btn-secondary" :disabled="page <= 1" @click="prev">上一页</button>
        <span>第 {{ page }} / {{ totalPages }} 页</span>
        <button class="btn btn-secondary" :disabled="page >= totalPages" @click="next">下一页</button>
      </div>
    </div>

    <div v-if="showForm" class="modal-mask" @click.self="closeForm">
      <div class="modal">
        <h3>{{ form.id ? '编辑商品' : '新增商品' }}</h3>

        <div class="form-grid">
          <label>名称</label>
          <input class="input" v-model="form.name" />

          <label>价格</label>
          <input class="input" v-model.number="form.price" @input="syncFormPriceToSingleSku" />

          <label>库存</label>
          <input class="input" v-model.number="form.stock" />

          <label>部位</label>
          <select class="input" v-model="form.part">
            <option value="">请选择部位</option>
            <option v-for="part in parts" :key="part" :value="part">
              {{ part }}
            </option>
            <option value="其他">其他</option>
          </select>

          <label>等级</label>
          <select class="input" v-model="form.grade">
            <option value="">请选择等级</option>
            <option v-for="grade in grades" :key="grade" :value="grade">
              {{ grade }}
            </option>
            <option value="其他">其他</option>
          </select>

          <label>状态</label>
          <select class="input" v-model.number="form.status">
            <option :value="1">上架</option>
            <option :value="0">下架</option>
          </select>

          <label>描述 <button type="button" class="btn-link" @click="aiGenDesc" :disabled="aiGenLoading">{{ aiGenLoading ? '生成中...' : 'AI生成描述' }}</button></label>
          <textarea class="input" rows="3" v-model="form.description"></textarea>

          <label>主图（OSS URL）</label>
          <div class="upload-row">
            <input class="input" v-model="form.image" placeholder="建议通过右侧上传生成 URL" />
            <input type="file" accept="image/*" @change="handleUpload" />
          </div>
          <label>商品的溯源信息</label>
          <textarea class="input" rows="8" v-model="form.traceabilityInfo" placeholder="请输入商品的溯源信息，支持任意格式"></textarea>

          <!-- 多规格配置：至少完整填写一个规格（名称、价格、库存必填） -->
          <label style="grid-column: 1 / span 2; margin-top: 10px;">多规格配置 <span class="required-hint">（至少完整填写一个规格）</span></label>
          <div style="grid-column: 1 / span 2;">
            <div class="sku-form" v-for="(sku, index) in form.skus" :key="index">
              <h4>规格 {{ index + 1 }} <span v-if="isSkuComplete(sku)" class="sku-complete-tag">已完整</span></h4>
              <div class="sku-inputs">
                <div class="sku-field">
                  <label>规格名称 <span class="required">*</span></label>
                  <input class="input" v-model="sku.skuName" placeholder="例如：1kg装" />
                </div>
                <div class="sku-field">
                  <label>价格 <span class="required">*</span></label>
                  <input class="input" v-model.number="sku.price" placeholder="0.00" type="number" step="0.01" min="0" @input="syncPriceWhenSingleSku(index)" />
                </div>
                <div class="sku-field">
                  <label>库存 <span class="required">*</span></label>
                  <input class="input" v-model.number="sku.stock" placeholder="0" type="number" min="0" @input="validateSkuStock(sku, index)" />
                  <span class="sku-stock-hint">最大库存: {{ form.stock }}</span>
                </div>
                <div class="sku-field">
                  <label>描述</label>
                  <input class="input" v-model="sku.description" placeholder="选填" />
                </div>
                <div class="sku-actions">
                  <button type="button" class="btn btn-danger" @click="removeSku(index)">删除</button>
                </div>
              </div>
            </div>
            <button type="button" class="btn btn-secondary" @click="addSku" style="margin-top: 10px;">添加规格</button>
          </div>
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
import {
  adminProductPage,
  adminCreateProduct,
  adminUpdateProduct,
  adminDeleteProduct,
  adminUpdateProductStatus,
  uploadImageToOss
} from '../../api/admin'
import { generateProductDescription } from '../../api/smart'

export default {
  name: 'AdminProducts',
  data() {
    return {
      loading: false,
      aiGenLoading: false,
      keyword: '',
      page: 1,
      size: 10,
      total: 0,
      products: [],
      showForm: false,
      parts: [],
      grades: [],
      form: {
        id: null,
        name: '',
        price: 0,
        stock: 0,
        description: '',
        image: '',
        part: '',
        grade: '',
        traceabilityInfo: '',
        status: 1,
        skus: []
      }
    }
  },
  computed: {
    totalPages() {
      const t = Math.ceil((Number(this.total) || 0) / this.size)
      return t <= 0 ? 1 : t
    }
  },
  mounted() {
    this.fetchData()
  },
  methods: {
    /** 仅一种规格时：上面“价格”变更，同步到该规格价格 */
    syncFormPriceToSingleSku() {
      if (this.form.skus && this.form.skus.length === 1) {
        const p = Number(this.form.price)
        if (!Number.isNaN(p)) this.form.skus[0].price = p
      }
    },
    /** 仅一种规格时：该规格价格变更，同步到上面“价格” */
    syncPriceWhenSingleSku(index) {
      if (this.form.skus && this.form.skus.length === 1 && index === 0) {
        const p = Number(this.form.skus[0].price)
        if (!Number.isNaN(p)) this.form.price = p
      }
    },
    /** 判断单个规格是否填写完整（名称、价格、库存均有效） */
    isSkuComplete(sku) {
      const name = (sku.skuName || '').trim()
      const price = Number(sku.price)
      const stock = Number(sku.stock)
      return name !== '' && !Number.isNaN(price) && price >= 0 && !Number.isNaN(stock) && stock >= 0
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await adminProductPage({
          page: this.page,
          size: this.size,
          keyword: this.keyword || undefined,
          sort: 'id',
          order: 'asc'
        })
        this.products = res?.records || []
        this.total = res?.total || 0
        
        // 提取部位和等级数据，去重后排序
        const allParts = [...new Set(this.products.map(p => p.part).filter(Boolean))].sort()
        const allGrades = [...new Set(this.products.map(p => p.grade).filter(Boolean))].sort()
        this.parts = allParts
        this.grades = allGrades
      } catch (e) {
        console.error(e)
        this.products = []
        this.total = 0
        this.parts = []
        this.grades = []
      } finally {
        this.loading = false
      }
    },
    doSearch() {
      this.page = 1
      this.fetchData()
    },
    prev() {
      if (this.page > 1) {
        this.page--
        this.fetchData()
      }
    },
    next() {
      if (this.page < this.totalPages) {
        this.page++
        this.fetchData()
      }
    },
    openCreate() {
      this.form = {
        id: null,
        name: '',
        price: 0,
        stock: 0,
        description: '',
        image: '',
        part: '',
        grade: '',
        traceabilityInfo: '',
        status: 1,
        skus: [{ skuName: '', price: 0, stock: 0, description: '' }]
      }
      this.showForm = true
    },
    openEdit(p) {
      this.form = {
        id: p.id,
        name: p.name || '',
        price: Number(p.price) || 0,
        stock: Number(p.stock) || 0,
        description: p.description || '',
        image: p.image || '',
        part: p.part || '',
        grade: p.grade || '',
        traceabilityInfo: p.traceabilityInfo || '',
        status: p.status == null ? 1 : Number(p.status),
        skus: (p.skus || []).map(sku => ({
          skuName: sku.skuName || '',
          price: Number(sku.price) || 0,
          stock: Number(sku.stock) || 0,
          description: sku.description || ''
        }))
      }
      // 确保至少有一个规格
      if (this.form.skus.length === 0) {
        this.form.skus = [{ skuName: '', price: 0, stock: 0, description: '' }]
      }
      this.showForm = true
    },
    // 添加规格
    addSku() {
        this.form.skus.push({ skuName: '', price: 0, stock: 0, description: '' })
      },
      validateSkuStock(sku, index) {
        if (sku.stock > this.form.stock) {
          sku.stock = this.form.stock
          this.$message.warning(`规格 ${index + 1} 的库存不能超过商品总库存 ${this.form.stock}`)
        }
      },
    // 删除规格
    removeSku(index) {
      if (this.form.skus.length > 1) {
        this.form.skus.splice(index, 1)
      } else {
        this.$message.warning('至少需要保留一个规格')
      }
    },
    closeForm() {
      this.showForm = false
    },
    async aiGenDesc() {
      if (!this.form.name) { this.$message.warning('请先填写商品名称'); return }
      this.aiGenLoading = true
      try {
        const productId = this.form.id
        if (productId) {
          const res = await generateProductDescription(productId)
          if (res && res.description) this.form.description = res.description
        } else {
          this.$message.info('请先保存商品后再生成描述')
        }
      } catch (e) { this.$message.error('生成失败') }
      finally { this.aiGenLoading = false }
    },
    async save() {
      try {
        // 验证至少有一个规格
        if (!this.form.skus || this.form.skus.length === 0) {
          this.$message.error('必须至少添加一种规格')
          return
        }
        // 至少有一个规格填写完整（规格名称、价格、库存均为必填）
        const hasCompleteSku = this.form.skus.some(sku => this.isSkuComplete(sku))
        if (!hasCompleteSku) {
          this.$message.error('请至少完整填写一个规格（规格名称、价格、库存均为必填）')
          return
        }
        // 若某规格填写了部分内容，则必须完整（避免半填）
        const hasIncompleteFilled = this.form.skus.some(sku => {
          const hasAny = ((sku.skuName || '').trim() !== '' || (sku.price != null && sku.price !== '') || (sku.stock != null && sku.stock !== ''))
          return hasAny && !this.isSkuComplete(sku)
        })
        if (hasIncompleteFilled) {
          this.$message.error('已填写的规格请完整填写（规格名称、价格、库存均为必填）')
          return
        }
        // 当只有一种规格时：规格价格与上面设置的价格一致，规格名称必须设置
        if (this.form.skus.length === 1) {
          const sku = this.form.skus[0]
          if (!(sku.skuName || '').trim()) {
            this.$message.error('只有一种规格时，规格名称必须设置')
            return
          }
          sku.price = Number(this.form.price)
          if (Number.isNaN(sku.price) || sku.price < 0) {
            this.$message.error('请设置有效的商品价格')
            return
          }
          sku.stock = this.form.stock
        }

        const payload = { ...this.form }
        if (payload.id) {
          await adminUpdateProduct(payload.id, payload)
        } else {
          await adminCreateProduct(payload)
        }
        this.showForm = false
        this.fetchData()
      } catch (e) {
        console.error(e)
        if (e.response && e.response.data && e.response.data.message) {
          this.$message.error(e.response.data.message)
        } else {
          this.$message.error('保存失败，请稍后重试')
        }
      }
    },
    async remove(p) {
      if (!p?.id) return
      if (!confirm('确定删除该商品吗？')) return
      try {
        await adminDeleteProduct(p.id)
        this.fetchData()
      } catch (e) {
        console.error(e)
      }
    },
    async toggleStatus(p) {
      try {
        const nextStatus = p.status === 1 ? 0 : 1
        await adminUpdateProductStatus(p.id, nextStatus)
        this.fetchData()
      } catch (e) {
        console.error(e)
      }
    },
    async handleUpload(e) {
      const file = e?.target?.files?.[0]
      if (!file) return
      try {
        const res = await uploadImageToOss(file)
        const url = res?.url || res?.data?.url
        if (url) this.form.image = url
      } catch (err) {
        console.error(err)
      } finally {
        e.target.value = ''
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom: 12px; }
.actions { display:flex; gap: 8px; align-items:center; }
.input { border:1px solid #ddd; border-radius: 8px; padding: 8px 10px; min-width: 240px; }
.btn { border:1px solid #e74c3c; background:#e74c3c; color:#fff; border-radius: 8px; padding: 8px 12px; cursor:pointer; }
.btn-secondary { background:#fff; color:#e74c3c; }
.btn-danger { background:#b00020; border-color:#b00020; }
.card { background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.table { width:100%; border-collapse: collapse; }
.table th, .table td { border-bottom:1px solid #f0f0f0; padding: 10px 8px; text-align:left; font-size: 13px; vertical-align: middle; }
.thumb { width: 44px; height: 44px; object-fit: cover; border-radius: 8px; border: 1px solid #eee; }
.link { border:none; background:transparent; color:#e74c3c; cursor:pointer; margin-right: 8px; }
.danger { color:#b00020; }
.pager { display:flex; justify-content:flex-end; gap: 10px; align-items:center; padding-top: 10px; }
.tag { display:inline-block; padding: 2px 8px; border-radius: 999px; font-size: 12px; }
.tag-up { background: rgba(46, 204, 113, 0.14); color:#2ecc71; }
.tag-down { background: rgba(149, 165, 166, 0.18); color:#666; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.35); display:flex; align-items:flex-start; justify-content:center; z-index: 2000; overflow-y: auto; padding: 20px 0; }
.modal { width: 720px; max-width: calc(100vw - 30px); background:#fff; border-radius: 12px; padding: 14px; max-height: calc(100vh - 40px); overflow-y: auto; }
.form-grid { display:grid; grid-template-columns: 160px 1fr; gap: 10px 12px; margin-top: 10px; align-items:center; }
textarea.input { min-width: 0; }
.upload-row { display:flex; gap: 10px; align-items:center; }
.preview { grid-column: 2 / span 1; }
.preview-img { max-width: 220px; border-radius: 10px; border: 1px solid #eee; }
.footer { display:flex; justify-content:flex-end; gap: 10px; margin-top: 12px; }

/* SKU 必填与完整提示 */
.required { color: #e74c3c; }
.required-hint { font-size: 12px; color: #666; font-weight: normal; }
.sku-complete-tag { font-size: 12px; color: #2ecc71; font-weight: normal; margin-left: 8px; }

/* SKU样式 */
.sku-form {
  background: #f9f9f9;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 15px;
}

.sku-form h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 14px;
  font-weight: 600;
}

.sku-inputs {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: flex-end;
}

.sku-field {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sku-field label {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}

.sku-field .input {
  min-width: 150px;
  max-width: 200px;
}

.sku-actions {
  display: flex;
  align-items: flex-end;
}
.sku-stock-hint {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
  display: block;
}

.sku-field {
  margin-bottom: 10px;
}

.sku-field label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

.sku-field input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.sku-inputs {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  align-items: end;
}

.sku-actions {
  display: flex;
  align-items: flex-end;
}

.sku-form {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
  background-color: #f9f9f9;
}

.sku-form h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
}

.btn-danger {
  background-color: #dc3545;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
}

.btn-danger:hover {
  background-color: #c82333;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
}

.btn-secondary:hover {
  background-color: #5a6268;
}

.btn {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn:hover {
  background-color: #0069d9;
}

.input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.input:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 0.2rem rgba(0, 123, 255, 0.25);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 15px;
  margin-bottom: 20px;
}

.form-grid label {
  font-weight: 500;
  align-self: center;
}

.modal {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  max-width: 800px;
  width: 100%;
  max-height: 80vh;
  overflow-y: auto;
  position: relative;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal .footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.page {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
}

.actions {
  display: flex;
  gap: 10px;
}

.card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.table {
  width: 100%;
  border-collapse: collapse;
}

.table th,
.table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

.table th {
  background-color: #f8f9fa;
  font-weight: 600;
}

.table tr:hover {
  background-color: #f8f9fa;
}

.thumb {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.tag {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.tag-up {
  background-color: #d4edda;
  color: #155724;
}

.tag-down {
  background-color: #f8d7da;
  color: #721c24;
}

.link {
  color: #007bff;
  text-decoration: none;
  cursor: pointer;
  margin-right: 15px;
}

.link:hover {
  text-decoration: underline;
}

.link.danger {
  color: #dc3545;
}

.pager {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 20px;
}

.upload-row {
  display: flex;
  gap: 10px;
  align-items: center;
}

.upload-row input[type="file"] {
  flex: 0 0 auto;
}

@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .actions {
    flex-wrap: wrap;
  }

  .sku-inputs {
    grid-template-columns: 1fr;
  }
}
</style>

