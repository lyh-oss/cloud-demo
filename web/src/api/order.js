import request from '@/utils/request'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/api/orders',
    method: 'post',
    data
  })
}

// 获取用户订单列表
export function getUserOrders(userId, status, page = 0, size = 10) {
  return request({
    url: '/api/orders',
    method: 'get',
    params: { userId, status, page, size }
  })
}

// 获取订单详情
export function getOrderDetail(orderId, userId) {
  return request({
    url: `/api/orders/${orderId}`,
    method: 'get',
    params: { userId }
  })
}

// 取消订单
export function cancelOrder(orderId, userId) {
  return request({
    url: `/api/orders/${orderId}/cancel`,
    method: 'put',
    params: { userId }
  })
}

// 确认收货
export function confirmOrder(orderId, userId) {
  return request({
    url: `/api/orders/${orderId}/confirm`,
    method: 'put',
    params: { userId }
  })
}

// 支付订单
export function payOrder(orderId, userId) {
  return request({
    url: `/api/orders/${orderId}/pay`,
    method: 'put',
    params: { userId }
  })
}

// 申请退款
export function applyRefund(orderId, userId, data) {
  return request({
    url: `/api/orders/${orderId}/refund`,
    method: 'post',
    params: { userId },
    data
  })
}

// 获取退款信息
export function getRefundInfo(orderId) {
  return request({
    url: `/api/orders/${orderId}/refund`,
    method: 'get'
  })
}
