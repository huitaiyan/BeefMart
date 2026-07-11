import request from './request'

// ========== 统计 ==========
export function adminGetStatsOverview() {
  return request.get('/admin/stats/overview')
}

// ========== 用户管理 ==========
// params.excludeCancelled=true 时仅返回正常用户（用户信息设置用）；不传则返回全部含已注销（用户信息维护用）
export function adminUserPage(params) {
  return request.get('/admin/users/page', { params })
}

export function adminGetUser(id) {
  return request.get(`/admin/users/${id}`)
}

export function adminCreateUser(data) {
  return request.post('/admin/users', data)
}

export function adminUpdateUser(data) {
  return request.put('/admin/users', data)
}

/** 删除用户（需传被删用户手机号、验证码、管理员密码） */
export function adminDeleteUser(id, data) {
  return request.delete(`/admin/users/${id}`, { data })
}

export function adminResetUserPassword(data) {
  return request.post('/admin/users/reset-password', data)
}

/** 修改用户前的验证：被修改用户手机号验证码 + 管理员密码 */
export function adminVerifyEditUser(userId, code, adminPassword) {
  return request.post('/admin/users/verify-edit', { userId, code, adminPassword })
}

// ========== 商品管理 ==========
export function adminProductPage(params) {
  return request.get('/admin/products/page', { params })
}

export function adminCreateProduct(data) {
  return request.post('/admin/products', data)
}

export function adminUpdateProduct(id, data) {
  return request.put(`/admin/products/${id}`, data)
}

export function adminDeleteProduct(id) {
  return request.delete(`/admin/products/${id}`)
}

export function adminUpdateProductStatus(id, status) {
  return request.put(`/admin/products/${id}/status`, null, { params: { status } })
}

// ========== 分类管理（复用现有接口，方法级鉴权已生效） ==========
export function getCategoryTree() {
  return request.get('/category/tree')
}

export function adminAddCategory(data) {
  return request.post('/category', data)
}

export function adminUpdateCategory(data) {
  return request.put('/category', data)
}

export function adminDeleteCategory(id) {
  return request.delete(`/category/${id}`)
}

// ========== OSS 图片上传（通用） ==========
export function uploadImageToOss(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/image', formData)
}

// ========== 系统配置：基本信息 ==========
export function getConfigBasic() {
  return request.get('/admin/config/basic')
}

export function putConfigBasic(data) {
  return request.put('/admin/config/basic', data)
}

// ========== 系统配置：首页界面 ==========
export function getConfigHome() {
  return request.get('/admin/config/home')
}

export function putConfigHome(data) {
  return request.put('/admin/config/home', data)
}

// ========== 优惠券管理 ==========
export function adminCouponList() {
  return request.get('/admin/coupon')
}

export function adminCouponCreate(data) {
  return request.post('/admin/coupon', data)
}

export function adminCouponDelete(id) {
  return request.delete(`/admin/coupon/${id}`)
}

/** 修改优惠券状态：status 0=停用，1=启用；路径 /status/update 避免与 /{id} 冲突 */
export function adminCouponUpdateStatus(id, status) {
  return request.post('/admin/coupon/status/update', { id, status })
}

// ========== 操作日志 ==========
export function adminLogPage(params) {
  return request.get('/admin/logs/page', { params })
}

export function adminLogDetail(id) {
  return request.get(`/admin/logs/${id}`)
}