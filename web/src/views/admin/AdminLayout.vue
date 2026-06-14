<template>
  <div class="admin-layout">
    <!-- 顶部导航 -->
    <header class="admin-header">
      <div class="header-content">
        <div class="logo">
          <span class="logo-icon">⚙️</span>
          <span class="logo-text">管理后台</span>
        </div>
        
        <nav class="header-nav">
          <router-link to="/admin" class="nav-link">首页</router-link>
          <router-link to="/admin/products" class="nav-link">商品管理</router-link>
          <router-link to="/admin/orders" class="nav-link">订单管理</router-link>
          <router-link to="/admin/users" class="nav-link">用户管理</router-link>
        </nav>
        
        <div class="header-right">
          <span class="admin-name">{{ adminName }}</span>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </header>
    
    <!-- 主内容区域 -->
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const adminName = ref('管理员')

onMounted(() => {
  const adminInfoStr = localStorage.getItem('adminInfo')
  if (adminInfoStr) {
    try {
      const adminInfo = JSON.parse(adminInfoStr)
      adminName.value = adminInfo.username || '管理员'
    } catch (e) {
      console.error('解析管理员信息失败', e)
    }
  }
})

const handleLogout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  router.push('/admin/login')
  window.location.reload()
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

.admin-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.logo-icon {
  font-size: 28px;
}

.header-nav {
  display: flex;
  gap: 8px;
}

.nav-link {
  padding: 8px 20px;
  color: #666;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-link:hover {
  background: #f5f7fa;
  color: #409eff;
}

.nav-link.router-link-active {
  background: #409eff;
  color: #fff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.admin-name {
  color: #666;
  font-size: 14px;
}

.logout-btn {
  padding: 8px 16px;
  background: #f56c6c;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.logout-btn:hover {
  background: #e64a4a;
}

.admin-main {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px 40px;
}
</style>
