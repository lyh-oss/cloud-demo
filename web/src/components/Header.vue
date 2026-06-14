<template>
  <el-header class="header">
    <div class="header-content">
      <div class="logo" @click="$router.push('/')">
        <el-icon :size="32"><ShoppingCart /></el-icon>
        <span>Cloud商城</span>
      </div>
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品"
          @keyup.enter="handleSearch"
          clearable
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
      <div class="nav-links">
        <el-button type="primary" link @click="$router.push('/cart')">
          <el-icon><ShoppingCart /></el-icon>
          购物车
        </el-button>
        <el-button type="primary" link @click="$router.push('/orders')">
          <el-icon><Document /></el-icon>
          我的订单
        </el-button>
        
        <template v-if="isLoggedIn">
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ username || '用户' }}
              <el-icon class="el-icon--right"><ChevronDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/favorites')">
                  <el-icon><Star /></el-icon>
                  我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><LogOut /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <el-button v-else type="primary" link @click="$router.push('/login')">
          <el-icon><User /></el-icon>
          登录/注册
        </el-button>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ShoppingCart, Document, User, ChevronDown, LogOut, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const searchKeyword = ref('')

const token = ref(localStorage.getItem('token') || '')
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

const isLoggedIn = computed(() => !!token.value)
const username = computed(() => userInfo.value?.username || userInfo.value?.email || '')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ name: 'Search', query: { keyword: searchKeyword.value } })
  }
}

const handleLogout = async () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('userInfo')
  token.value = ''
  userInfo.value = null
  ElMessage.success('退出成功')
  router.push('/')
}

onMounted(() => {
  console.log('Header mounted')
})
</script>

<style scoped>
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 70px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.search-box {
  width: 500px;
}

.nav-links {
  display: flex;
  gap: 16px;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 12px;
  cursor: pointer;
  color: #409eff;
}
</style>