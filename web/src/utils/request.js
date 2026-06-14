import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '',
  timeout: 15000
})

const authPaths = ['/api/auth/login', '/api/auth/register', '/api/auth/admin/login', 
                  '/api/auth/send-verify-code', '/api/auth/reset-password']
const silentPaths = ['/api/users/me', '/api/client/banners', '/api/client/categories']

request.interceptors.request.use(
  config => {
    const isAdminRequest = config.url?.includes('/api/admin')
    const token = isAdminRequest 
      ? localStorage.getItem('adminToken') 
      : localStorage.getItem('token')
    
    if (token && !authPaths.some(path => config.url?.includes(path))) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    console.log('Response received:', response.config.url, response.data)
    const res = response.data
    if (res.code === 200 || res.code === 0) {
      return res
    } else {
      const isSilent = silentPaths.some(path => response.config.url?.includes(path))
      if (!isSilent) {
        ElMessage.error(res.msg || res.message || '请求失败')
      }
      return Promise.reject(new Error(res.msg || res.message || '请求失败'))
    }
  },
  error => {
    console.error('Response error:', error.response?.status, error.response?.data, error.message)
    
    const isAdminRequest = error.config?.url?.includes('/api/admin')
    const isAuthRequest = error.config?.url?.includes('/api/auth')
    const currentPath = window.location.pathname
    
    // 只在明确收到 401 响应且不在登录页时处理
    if (error.response?.status === 401 && !isAuthRequest) {
      console.error('401 Unauthorized - token expired or invalid')
      
      if (isAdminRequest) {
        localStorage.removeItem('adminToken')
        localStorage.removeItem('adminInfo')
        ElMessage.error('管理员登录已过期，请重新登录')
        if (!currentPath.includes('/admin/login')) {
          window.location.href = '/admin/login'
        }
      } else {
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('userInfo')
        ElMessage.error('登录已过期，请重新登录')
        if (!currentPath.includes('/login')) {
          window.location.href = '/login'
        }
      }
    } else {
      // 网络错误不自动跳转，只提示用户（管理员API请求不提示，避免干扰）
      const isSilent = silentPaths.some(path => error.config?.url?.includes(path))
      if (!isSilent && !isAdminRequest) {
        ElMessage.error(error.response?.data?.message || error.message || '网络错误')
      }
    }
    
    return Promise.reject(error)
  }
)

export default request
