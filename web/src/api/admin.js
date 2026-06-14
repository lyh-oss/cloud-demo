import request from '@/utils/request'

export const adminApi = {
  login(data) {
    return request({
      url: '/api/auth/admin/login',
      method: 'post',
      data
    })
  },

  logout() {
    return request({
      url: '/api/auth/logout',
      method: 'post'
    })
  },

  getDashboard() {
    return request({
      url: '/api/admin/dashboard',
      method: 'get'
    })
  },

  getSalesTrend(days = 7) {
    return request({
      url: '/api/admin/statistics/sales-trend',
      method: 'get',
      params: { days }
    })
  },

  getCategorySales() {
    return request({
      url: '/api/admin/statistics/category-sales',
      method: 'get'
    })
  },

  getTopProducts(limit = 10) {
    return request({
      url: '/api/admin/statistics/top-products',
      method: 'get',
      params: { limit }
    })
  },

  getUsers(params) {
    return request({
      url: '/api/admin/users',
      method: 'get',
      params
    })
  },

  getUserDetail(id) {
    return request({
      url: `/api/admin/users/${id}`,
      method: 'get'
    })
  },

  updateUserStatus(id, status) {
    return request({
      url: `/api/admin/users/${id}/status`,
      method: 'put',
      params: { status }
    })
  },

  getProducts(params) {
    return request({
      url: '/api/admin/products',
      method: 'get',
      params
    })
  },

  getProductDetail(id) {
    return request({
      url: `/api/admin/products/${id}`,
      method: 'get'
    })
  },

  createProduct(data) {
    return request({
      url: '/api/admin/products',
      method: 'post',
      data
    })
  },

  updateProduct(id, data) {
    return request({
      url: `/api/admin/products/${id}`,
      method: 'put',
      data
    })
  },

  deleteProduct(id) {
    return request({
      url: `/api/admin/products/${id}`,
      method: 'delete'
    })
  },

  updateProductStatus(id, status) {
    return request({
      url: `/api/admin/products/${id}/status`,
      method: 'put',
      params: { status }
    })
  },

  batchDeleteProducts(ids) {
    return request({
      url: '/api/admin/products/batch/delete',
      method: 'post',
      data: ids
    })
  },

  batchUpdateProductStatus(data) {
    return request({
      url: '/api/admin/products/batch/update-status',
      method: 'post',
      data
    })
  },

  getCategories(params) {
    return request({
      url: '/api/admin/categories',
      method: 'get',
      params
    })
  },

  createCategory(data) {
    return request({
      url: '/api/admin/categories',
      method: 'post',
      data
    })
  },

  updateCategory(id, data) {
    return request({
      url: `/api/admin/categories/${id}`,
      method: 'put',
      data
    })
  },

  deleteCategory(id) {
    return request({
      url: `/api/admin/categories/${id}`,
      method: 'delete'
    })
  },

  updateCategoryStatus(id, status) {
    return request({
      url: `/api/admin/categories/${id}/status`,
      method: 'put',
      params: { status }
    })
  },

  getOrders(params) {
    return request({
      url: '/api/admin/orders',
      method: 'get',
      params
    })
  },

  getOrderDetail(orderId) {
    return request({
      url: `/api/admin/orders/${orderId}`,
      method: 'get'
    })
  },

  updateOrderStatus(orderId, status) {
    return request({
      url: `/api/admin/orders/${orderId}/status`,
      method: 'put',
      params: { status }
    })
  },

  deliverOrder(orderId, data) {
    return request({
      url: `/api/admin/orders/${orderId}/deliver`,
      method: 'put',
      params: data
    })
  },

  cancelOrder(orderId) {
    return request({
      url: `/api/admin/orders/${orderId}/cancel`,
      method: 'put'
    })
  },

  approveRefund(refundId) {
    return request({
      url: `/api/admin/orders/refunds/${refundId}/approve`,
      method: 'put'
    })
  },

  rejectRefund(refundId) {
    return request({
      url: `/api/admin/orders/refunds/${refundId}/reject`,
      method: 'put'
    })
  },

  exportOrders() {
    return request({
      url: '/api/admin/orders/export',
      method: 'get',
      responseType: 'blob'
    })
  },

  batchUpdateOrderStatus(data) {
    return request({
      url: '/api/admin/orders/batch/update-status',
      method: 'post',
      data
    })
  },

  batchDeliverOrders(data) {
    return request({
      url: '/api/admin/orders/batch/deliver',
      method: 'post',
      data
    })
  },

  getEvaluations(params) {
    return request({
      url: '/api/admin/evaluations',
      method: 'get',
      params
    })
  },

  deleteEvaluation(id) {
    return request({
      url: `/api/admin/evaluations/${id}`,
      method: 'delete'
    })
  },

  batchDeleteEvaluations(ids) {
    return request({
      url: '/api/admin/evaluations/batch/delete',
      method: 'post',
      data: ids
    })
  }
}

export default adminApi
