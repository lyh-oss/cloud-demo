import request from '@/utils/request'

export function login(email, password) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data: { email, password, remember: false }
  })
}

export function register(email, password, verifyCode) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data: { email, password, verifyCode }
  })
}

export function adminLogin(username, password) {
  return request({
    url: '/api/auth/admin/login',
    method: 'post',
    data: { username, password }
  })
}

export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}

export function sendVerifyCode(email, type) {
  return request({
    url: '/api/auth/send-verify-code',
    method: 'post',
    data: { email, type }
  })
}

export function resetPassword(email, verifyCode, newPassword) {
  return request({
    url: '/api/auth/reset-password',
    method: 'post',
    data: { email, verifyCode, newPassword }
  })
}

export function getCurrentUser() {
  return request({
    url: '/api/auth/current',
    method: 'get'
  })
}