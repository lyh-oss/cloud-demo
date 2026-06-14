<template>
  <div class="test-page">
    <h2>🔧 管理员功能测试页面</h2>
    
    <div class="card">
      <h3>localStorage 状态</h3>
      <div class="status-item">
        <span class="label">adminToken:</span>
        <span class="value" :class="{ 'has-value': !!adminToken, 'no-value': !adminToken }">
          {{ adminToken ? '已设置' : '未设置' }}
        </span>
      </div>
      <div class="status-item" v-if="adminInfo">
        <span class="label">adminInfo:</span>
        <span class="value">{{ adminInfo }}</span>
      </div>
      
      <div class="button-group">
        <button @click="clearStorage" class="btn danger">清除数据</button>
        <button @click="setTestToken" class="btn">设置测试 Token</button>
      </div>
    </div>

    <div class="card">
      <h3>快捷操作</h3>
      <div class="button-group">
        <button @click="goToLogin" class="btn">去登录页</button>
        <button @click="goToDashboard" class="btn primary">去仪表盘</button>
        <button @click="testApi" class="btn">测试 API</button>
      </div>
    </div>

    <div class="card" v-if="apiResult">
      <h3>API 测试结果</h3>
      <pre>{{ apiResult }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi } from '@/api/admin'

const router = useRouter()

const adminToken = ref(localStorage.getItem('adminToken'))
const adminInfo = ref(localStorage.getItem('adminInfo'))
const apiResult = ref('')

const refreshStatus = () => {
  adminToken.value = localStorage.getItem('adminToken')
  adminInfo.value = localStorage.getItem('adminInfo')
}

const clearStorage = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  refreshStatus()
  console.log('已清除数据')
}

const setTestToken = () => {
  localStorage.setItem('adminToken', 'test-token-12345')
  localStorage.setItem('adminInfo', JSON.stringify({ username: 'test-admin' }))
  refreshStatus()
  console.log('已设置测试 Token')
}

const goToLogin = () => {
  router.push('/admin/login')
}

const goToDashboard = () => {
  router.push('/admin')
}

const testApi = async () => {
  try {
    console.log('测试 API...')
    const response = await adminApi.getDashboard()
    apiResult.value = JSON.stringify(response, null, 2)
    console.log('API 响应:', response)
  } catch (error) {
    apiResult.value = '错误: ' + (error.message || JSON.stringify(error))
    console.error('API 错误:', error)
  }
}
</script>

<style scoped>
.test-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.test-page h2 {
  margin-bottom: 20px;
  color: #2d3748;
}

.card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.card h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #2d3748;
}

.status-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #e2e8f0;
}

.label {
  font-weight: 500;
  color: #4a5568;
}

.value {
  font-family: monospace;
}

.value.has-value {
  color: #48bb78;
}

.value.no-value {
  color: #e53e3e;
}

.button-group {
  margin-top: 16px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  background: #e2e8f0;
  color: #2d3748;
}

.btn:hover {
  background: #cbd5e0;
}

.btn.primary {
  background: #4299e1;
  color: white;
}

.btn.primary:hover {
  background: #3182ce;
}

.btn.danger {
  background: #e53e3e;
  color: white;
}

.btn.danger:hover {
  background: #c53030;
}

pre {
  background: #f7fafc;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
  font-size: 12px;
}
</style>
