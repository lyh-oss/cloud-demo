import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, register, logout, getCurrentUser, sendVerifyCode, resetPassword } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(parseInt(localStorage.getItem('userId') || '1'))
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const isLoggedIn = ref(!!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
    isLoggedIn.value = !!newToken
  }

  const setUserId = (id) => {
    userId.value = id
    localStorage.setItem('userId', String(id))
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const loginAction = async (email, password) => {
    try {
      const result = await login(email, password)
      if (result.data) {
        setToken(result.data.token)
        setUserInfo(result.data.userInfo)
        setUserId(result.data.userInfo.id)
        return result.data
      }
      throw new Error(result.message || '登录失败')
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    }
  }

  const registerAction = async (email, password, verifyCode) => {
    try {
      console.log('开始注册，参数:', { email, password, verifyCode })
      const result = await register(email, password, verifyCode)
      console.log('注册成功，返回数据:', result)
      return result.data
    } catch (error) {
      console.error('注册失败:', error)
      throw error
    }
  }

  const logoutAction = async () => {
    try {
      await logout()
    } catch (e) {
      console.error('Logout error:', e)
    } finally {
      token.value = ''
      userId.value = 1
      userInfo.value = null
      isLoggedIn.value = false
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('userInfo')
    }
  }

  const getCurrentUserAction = async () => {
    if (!token.value) return null
    const result = await getCurrentUser()
    if (result.data) {
      setUserInfo(result.data)
    }
    return result.data
  }

  const sendVerifyCodeAction = async (email, type) => {
    try {
      console.log('发送验证码，参数:', { email, type })
      const result = await sendVerifyCode(email, type)
      console.log('验证码发送结果:', result)
      return result.data
    } catch (error) {
      console.error('发送验证码失败:', error)
      throw error
    }
  }

  const resetPasswordAction = async (email, verifyCode, newPassword) => {
    try {
      console.log('重置密码，参数:', { email, verifyCode })
      const result = await resetPassword(email, verifyCode, newPassword)
      console.log('密码重置结果:', result)
      return result.data
    } catch (error) {
      console.error('重置密码失败:', error)
      throw error
    }
  }

  return {
    token,
    userId,
    userInfo,
    isLoggedIn,
    setToken,
    setUserId,
    setUserInfo,
    loginAction,
    registerAction,
    logoutAction,
    getCurrentUserAction,
    sendVerifyCodeAction,
    resetPasswordAction
  }
})
