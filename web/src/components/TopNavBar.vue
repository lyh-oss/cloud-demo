<template>
  <header class="top-navbar">
    <div class="navbar-content">
      <!-- 左侧导航 -->
      <div class="nav-left">
        <span class="welcome-text">您好，欢迎来到云商城</span>
        <div class="auth-buttons" v-if="!isLoggedIn">
          <router-link to="/login" class="auth-link">登录</router-link>
          <span class="divider">|</span>
          <router-link to="/login" class="auth-link">注册</router-link>
        </div>
        <div class="user-info" v-else>
          <span class="username">{{ userInfo?.username || '用户' }}</span>
          <a href="#" @click.prevent="handleLogout" class="auth-link">退出</a>
        </div>
      </div>

      <!-- 右侧导航 -->
      <nav class="nav-right">
        <router-link to="/orders" class="nav-item">我的订单</router-link>
        <span class="divider">|</span>
        <router-link to="/favorites" class="nav-item">我的收藏</router-link>
        <span class="divider">|</span>
        <router-link to="/my-evaluations" class="nav-item">我的评价</router-link>
        <span class="divider">|</span>
        <router-link to="/profile" class="nav-item">个人信息</router-link>
        <span class="divider">|</span>
        <router-link to="/admin/login" class="nav-item admin-link">管理后台</router-link>
        <span class="divider">|</span>
        <router-link to="/cart" class="nav-item cart-link">
          <span>购物车</span>
        </router-link>
      </nav>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-content">
        <router-link to="/" class="logo">
          <span class="logo-icon">☁️</span>
          <span class="logo-text">云商城</span>
        </router-link>

        <div class="search-box">
          <input
            type="text"
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            placeholder="搜索商品"
            class="search-input"
          />
          <button class="search-btn" @click="handleSearch">搜索</button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const userInfo = ref(null)
const searchKeyword = ref('')

const isLoggedIn = computed(() => {
  return !!localStorage.getItem('token')
})

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value } })
  }
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('userInfo')
  router.push('/')
  window.location.reload()
}

onMounted(() => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    try {
      userInfo.value = JSON.parse(userInfoStr)
    } catch (e) {
      console.error('解析用户信息失败', e)
    }
  }
})
</script>

<style scoped>
.top-navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.navbar-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 10px 0;
  font-size: 13px;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.welcome-text {
  color: #999;
  font-size: 13px;
}

.auth-link {
  color: #409eff;
  padding: 4px 12px;
  border-radius: 4px;
  transition: all 0.3s;
  text-decoration: none;
}

.auth-link:hover {
  background: #409eff;
  color: #fff;
}

.divider {
  color: #ddd;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-item {
  color: #666;
  text-decoration: none;
  padding: 6px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-item:hover {
  color: #409eff;
  background: #f5f7fa;
}

.cart-link {
  background: #409eff;
  color: #fff;
}

.cart-link:hover {
  background: #66b1ff;
  color: #fff;
}

.admin-link {
  background: #E6A23C;
  color: #fff;
}

.admin-link:hover {
  background: #F0C78A;
  color: #fff;
}

/* 搜索区域 */
.search-section {
  background: #fff;
  padding: 24px 0;
  border-bottom: 1px solid #eee;
}

.search-content {
  display: flex;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  gap: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  text-decoration: none;
}

.logo-icon {
  font-size: 36px;
}

.logo-text {
  letter-spacing: 2px;
}

.search-box {
  flex: 1;
  max-width: 600px;
  display: flex;
}

.search-input {
  flex: 1;
  height: 40px;
  padding: 0 20px;
  border: 2px solid #409eff;
  border-right: none;
  border-radius: 20px 0 0 20px;
  font-size: 14px;
  outline: none;
}

.search-input:focus {
  border-color: #66b1ff;
}

.search-btn {
  height: 40px;
  padding: 0 32px;
  background: #409eff;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border: none;
  border-radius: 0 20px 20px 0;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn:hover {
  background: #66b1ff;
}
</style>