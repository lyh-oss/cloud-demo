import request from '@/utils/request'

// 获取购物车列表
export function getCartList(userId) {
  return request({
    url: '/api/cart',
    method: 'get',
    params: { userId }
  })
}

// 添加商品到购物车
export function addCartItem(userId, data) {
  return request({
    url: '/api/cart/items',
    method: 'post',
    params: { userId },
    data
  })
}

// 更新购物车商品数量
export function updateCartQuantity(userId, cartItemId, quantity) {
  return request({
    url: `/api/cart/items/${cartItemId}/quantity`,
    method: 'put',
    params: { userId, quantity }
  })
}

// 删除购物车商品
export function deleteCartItem(userId, cartItemId) {
  return request({
    url: `/api/cart/items/${cartItemId}`,
    method: 'delete',
    params: { userId }
  })
}

// 批量删除购物车商品
export function deleteCartItems(userId, cartItemIds) {
  return request({
    url: '/api/cart/items',
    method: 'delete',
    params: { userId },
    data: cartItemIds
  })
}

// 切换购物车商品选中状态
export function toggleCartItemSelect(userId, cartItemId) {
  return request({
    url: `/api/cart/items/${cartItemId}/selected`,
    method: 'put',
    params: { userId }
  })
}

// 全选/反选购物车
export function toggleSelectAll(userId, selected) {
  return request({
    url: '/api/cart/selected',
    method: 'put',
    params: { userId, selected }
  })
}

// 清空购物车
export function clearCart(userId) {
  return request({
    url: '/api/cart',
    method: 'delete',
    params: { userId }
  })
}

// 获取结算购物车
export function getCheckoutCart(userId) {
  return request({
    url: '/api/cart/checkout',
    method: 'get',
    params: { userId }
  })
}
