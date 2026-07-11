import request from './request'

// 用户登录
export async function login(data) {
  const response = await request({
    url: '/auth/login',
    method: 'post',
    data
  });
  // 从响应体中获取token
  const token = response.data.token;
  if (token) {
    localStorage.setItem('token', token);
    // 打印token，用于调试
    console.log('登录成功，token已存储:', token);
  } else {
    // 打印响应，用于调试
    console.log('登录成功，但未获取到token:', response);
  }
  return response;
}

// 用户注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 获取当前用户信息
export function getCurrentUser() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}

// 更新用户信息
export function updateUser(data) {
  return request({
    url: '/auth/me',
    method: 'put',
    data
  })
}

// 重置密码（需登录，旧密码+新密码）
export function resetPassword(oldPassword, newPassword) {
  return request({
    url: '/auth/reset-password',
    method: 'put',
    params: {
      oldPassword,
      newPassword
    }
  })
}

// 忘记密码：通过用户名+手机号+验证码重置（无需登录，用户名与手机号须属于同一用户）
export function forgotPasswordReset(data) {
  return request({
    url: '/auth/forgot-password-reset',
    method: 'post',
    data
  })
}

// 发送验证码
export function sendVerificationCode(phone) {
  return request({
    url: '/auth/send-code',
    method: 'post',
    params: {
      phone
    }
  })
}

// 验证验证码
export function verifyVerificationCode(phone, code) {
  return request({
    url: '/auth/verify-code',
    method: 'post',
    params: {
      phone,
      code
    }
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/auth/change-password',
    method: 'post',
    data
  })
}

// 发送短信验证码
export function sendSmsCode(phone) {
  return request({
    url: '/auth/sms-code',
    method: 'post',
    params: {
      phone
    }
  })
}

// 绑定手机号
export function bindPhone(data) {
  return request({
    url: '/auth/bind-phone',
    method: 'post',
    data
  })
}

// 修改手机号
export function changePhone(data) {
  return request({
    url: '/auth/change-phone',
    method: 'post',
    data
  })
}

// 发送邮箱验证码
export function sendEmailCode(email) {
  return request({
    url: '/auth/email-code',
    method: 'post',
    params: {
      email
    }
  })
}

// 绑定邮箱
export function bindEmail(data) {
  return request({
    url: '/auth/bind-email',
    method: 'post',
    data
  })
}

// 修改邮箱
export function changeEmail(data) {
  return request({
    url: '/auth/change-email',
    method: 'post',
    data
  })
}