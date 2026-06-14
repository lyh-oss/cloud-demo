import request from '@/utils/request'

// 获取商品详情
export function getProductById(id) {
  return request({
    url: `/api/client/products/${id}`,
    method: 'get'
  })
}

// 搜索商品
export function searchProducts(params) {
  return request({
    url: '/api/client/products/search',
    method: 'get',
    params
  })
}

// 获取首页数据
export function getHomeData() {
  return request({
    url: '/api/client/products/home',
    method: 'get'
  })
}

// 获取热门搜索关键词
export function getHotSearch() {
  return request({
    url: '/api/client/products/hot-search',
    method: 'get'
  })
}

// 批量获取商品
export function getProductsByIds(ids) {
  return request({
    url: '/api/client/products/batch',
    method: 'get',
    params: { ids }
  })
}

// 按分类获取商品
export function getProductsByCategory(categoryId, pageNum = 1, pageSize = 10) {
  return request({
    url: `/api/client/products/category/${categoryId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

// 收藏相关API
export function getFavorites(userId, pageNum = 1, pageSize = 10) {
  return request({
    url: `/api/client/favorites/user/${userId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

export function getFavoriteProducts(userId) {
  return request({
    url: `/api/client/favorites/user/${userId}/products`,
    method: 'get'
  })
}

export function isFavorite(userId, productId) {
  return request({
    url: `/api/client/favorites/user/${userId}/product/${productId}`,
    method: 'get'
  })
}

export function addFavorite(userId, productId) {
  return request({
    url: `/api/client/favorites/user/${userId}/product/${productId}`,
    method: 'post'
  })
}

export function removeFavorite(userId, productId) {
  return request({
    url: `/api/client/favorites/user/${userId}/product/${productId}`,
    method: 'delete'
  })
}
