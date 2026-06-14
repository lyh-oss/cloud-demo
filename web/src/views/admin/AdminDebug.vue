<template>
  <div class="test-page">
    <h1>管理员登录测试页面</h1>
    
    <div class="section">
      <h2>当前状态</h2>
      <div class="info-box">
        <p><strong>adminToken:</strong> {{ hasAdminToken ? '已设置' : '未设置' }}</p>
        <p><strong>adminInfo:</strong> {{ adminInfoStr || '未设置' }}</p>
      </div>
    </div>

    <div class="section">
      <h2>快速操作</h2>
      <div class="button-group">
        <button @click="clearStorage" class="btn btn-danger">清除所有存储</button>
        <button @click="setTestToken" class="btn btn-success">设置测试Token</button>
        <button @click="goToLogin" class="btn btn-primary">去登录页</button>
        <button @click="goToAdmin" class="btn btn-primary">去管理后台</button>
      </div>
    </div>

    <div class="section">
      <h2>路由信息</h2>
      <div class="info-box">
        <p><strong>当前路径:</strong> {{ currentPath }}</p>
        <p><strong>路由名称:</strong> {{ currentRouteName }}</p>
      </div>
    </div>

    <div class="section">
      <h2>使用说明</h2>
      <ol>
        <li>如果一直跳转，先点击"清除所有存储"</li>
        <li>然后点击"去登录页"进入登录页面</li>
        <li>使用正确的管理员账号登录</li>
        <li>登录成功后会自动跳转到管理后台</li>
      </ol>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const hasAdminToken = ref(false)
const adminInfoStr = ref('')
const currentPath = ref('')
const currentRouteName = ref('')

onMounted(() => {
  checkStatus()
})

const checkStatus = () => {
  const token = localStorage.getItem('adminToken')
  const info = localStorage.getItem('adminInfo')
  
  hasAdminToken.value = !!token
  adminInfoStr.value = info || ''
  currentPath.value = route.path
  currentRouteName.value = route.name || '未知'
}

const clearStorage = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  localStorage.removeItem('adminUsername')
  alert('已清除所有管理员相关存储')
  checkStatus()
}

const setTestToken = () => {
  localStorage.setItem('adminToken', 'test-token-' + Date.now())
  localStorage.setItem('adminInfo', JSON.stringify({
    username: 'test-admin',
    id: 1,
    role: 'admin'
  }))
  alert('已设置测试Token')
  checkStatus()
}

const goToLogin = () => {
  router.push('/admin/login')
}

const goToAdmin = () => {
  router.push('/admin')
}
</script>

<style scoped>
.test-page {
  max-width: 800px;
  margin: 40px auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

h1 {
  color: #2d3748;
  text-align: center;
}

.section {
  margin: 30px 0;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

h2 {
  color: #4a5568;
  margin-top: 0;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 10px;
}

.info-box {
  background: #f7fafc;
  padding: 15px;
  border-radius: 6px;
  border-left: 4px solid #667eea;
}

.info-box p {
  margin: 8px 0;
  color: #4a5568;
}

.button-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-primary {
  background: #3182ce;
  color: white;
}

.btn-primary:hover {
  background: #2c5282;
}

.btn-success {
  background: #38a169;
  color: white;
}

.btn-success:hover {
  background: #2f855a;
}

.btn-danger {
  background: #e53e3e;
  color: white;
}

.btn-danger:hover {
  background: #c53030;
}

ol {
  color: #4a5568;
  line-height: 2;
}

ol li {
  margin: 8px 0;
}
</style>
