import request from '@/utils/request'

// 获取所有分类
export function getAllCategories() {
  return request({
    url: '/api/client/categories',
    method: 'get'
  })
}

// 获取分类树
export function getCategoryTree() {
  return request({
    url: '/api/client/categories/tree',
    method: 'get'
  })
}

// 获取分类详情
export function getCategoryById(id) {
  return request({
    url: `/api/client/categories/${id}`,
    method: 'get'
  })
}

// 按父分类获取子分类
export function getCategoriesByParentId(parentId) {
  return request({
    url: `/api/client/categories/parent/${parentId}`,
    method: 'get'
  })
}
