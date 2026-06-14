import request from '@/utils/request'

export function getProductEvaluations(productId, pageNum = 1, pageSize = 10) {
  return request({
    url: `/api/client/evaluations/product/${productId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

export function getEvaluationCount(productId) {
  return request({
    url: `/api/client/evaluations/product/${productId}/count`,
    method: 'get'
  })
}

export function createEvaluation(data) {
  return request({
    url: '/api/client/evaluations',
    method: 'post',
    data
  })
}

export function getUserEvaluations(userId, pageNum = 1, pageSize = 10) {
  return request({
    url: `/api/client/evaluations/user/${userId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

export function deleteEvaluation(id, userId) {
  return request({
    url: `/api/client/evaluations/${id}`,
    method: 'delete',
    params: { userId }
  })
}
