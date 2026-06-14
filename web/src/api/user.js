import request from '@/utils/request'

// 获取用户信息
export function getUserInfo(userId) {
  return request({
    url: '/api/users/me',
    method: 'get',
    params: { userId }
  })
}

// 更新用户信息
export function updateUserInfo(userId, data) {
  return request({
    url: '/api/users/me',
    method: 'put',
    params: { userId },
    data
  })
}

// 更新密码
export function updatePassword(userId, data) {
  return request({
    url: '/api/users/me/password',
    method: 'put',
    params: { userId },
    data
  })
}
