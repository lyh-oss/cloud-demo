import request from '@/utils/request'

// 获取用户地址列表
export function getAddresses(userId) {
  return request({
    url: '/api/addresses',
    method: 'get',
    params: { userId }
  })
}

// 添加地址
export function addAddress(userId, data) {
  return request({
    url: '/api/addresses',
    method: 'post',
    params: { userId },
    data
  })
}

// 更新地址
export function updateAddress(userId, id, data) {
  return request({
    url: `/api/addresses/${id}`,
    method: 'put',
    params: { userId },
    data
  })
}

// 删除地址
export function deleteAddress(userId, id) {
  return request({
    url: `/api/addresses/${id}`,
    method: 'delete',
    params: { userId }
  })
}

// 设置默认地址
export function setDefaultAddress(userId, id) {
  return request({
    url: `/api/addresses/${id}/default`,
    method: 'put',
    params: { userId }
  })
}
