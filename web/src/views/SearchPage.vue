<template>
  <div class="search-page">
    <TopNavBar />

    <main class="search-main">
      <div class="search-header">
        <h1>搜索结果：{{ keyword }}</h1>
        <p>找到 {{ total }} 个商品</p>
      </div>

      <div class="search-filters">
        <div class="filter-item">
          <span class="filter-label">销量：</span>
          <button
            :class="['filter-btn', { active: orderBy === 'sales' }]"
            @click="orderBy = 'sales'"
          >
            销量
          </button>
          <button
            :class="['filter-btn', { active: orderBy === 'price_asc' }]"
            @click="orderBy = 'price_asc'"
          >
            价格↑
          </button>
          <button
            :class="['filter-btn', { active: orderBy === 'price_desc' }]"
            @click="orderBy = 'price_desc'"
          >
            价格↓
          </button>
        </div>
      </div>

      <div class="search-results" v-if="products.length > 0">
        <ProductCard
          v-for="product in products"
          :key="product.id"
          :product="product"
        />
      </div>

      <div class="no-results" v-else>
        <div class="no-results-icon">🔍</div>
        <h2>没有找到相关商品</h2>
        <p>试试其他关键词</p>
        <button class="back-btn" @click="$router.push('/')">返回首页</button>
      </div>

      <div class="load-more" v-if="hasMore">
        <button class="load-more-btn" @click="loadMore" :disabled="loading">
          {{ loading ? '加载中...' : '加载更多' }}
        </button>
      </div>
    </main>

    <FooterSection />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import TopNavBar from '@/components/TopNavBar.vue'
import ProductCard from '@/components/ProductCard.vue'
import FooterSection from '@/components/FooterSection.vue'
import { productApi } from '@/api'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const products = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 20
const hasMore = ref(false)
const loading = ref(false)
const orderBy = ref('sales')

const loadProducts = async (append = false) => {
  loading.value = true
  try {
    const sortMap = {
      'sales': { sortBy: 'salesCount', sortOrder: 'desc' },
      'price_asc': { sortBy: 'price', sortOrder: 'asc' },
      'price_desc': { sortBy: 'price', sortOrder: 'desc' }
    }
    const sort = sortMap[orderBy.value] || sortMap['sales']
    
    const res = await productApi.searchProducts({
      keyword: keyword.value,
      pageNum: page.value,
      pageSize: pageSize,
      sortBy: sort.sortBy,
      sortOrder: sort.sortOrder
    })
    
    if (append) {
      products.value = [...products.value, ...(res.data?.content || [])]
    } else {
      products.value = res.data?.content || []
    }
    total.value = res.data?.totalElements || 0
    hasMore.value = products.value.length < total.value
  } catch (error) {
    console.error('搜索商品失败:', error)
    if (!append) {
      products.value = []
      total.value = 0
    }
  } finally {
    loading.value = false
  }
}

const loadMore = async () => {
  page.value++
  await loadProducts(true)
}

watch(() => route.query.keyword, (newKeyword) => {
  keyword.value = newKeyword || ''
  page.value = 1
  loadProducts()
}, { immediate: true })

watch(orderBy, () => {
  page.value = 1
  loadProducts()
})
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background: var(--bg-color);
}

.search-main {
  width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
}

.search-header {
  display: flex;
  align-items: baseline;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
}

.search-header h1 {
  font-size: 24px;
  color: var(--text-primary);
}

.search-header p {
  font-size: 14px;
  color: var(--text-secondary);
}

.search-filters {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 16px;
  background: #fff;
  border-radius: var(--radius-medium);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.filter-btn {
  padding: 6px 16px;
  background: var(--bg-light);
  border-radius: var(--radius-small);
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.filter-btn:hover,
.filter-btn.active {
  background: var(--primary-color);
  color: #fff;
}

.search-results {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.no-results {
  text-align: center;
  padding: 80px 0;
}

.no-results-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.no-results h2 {
  font-size: 20px;
  color: var(--text-primary);
  margin-bottom: 10px;
}

.no-results p {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.back-btn {
  padding: 10px 30px;
  background: var(--primary-color);
  color: #fff;
  border-radius: var(--radius-round);
  font-size: 14px;
  cursor: pointer;
}

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.load-more-btn {
  padding: 12px 60px;
  background: #fff;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-round);
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.load-more-btn:hover:not(:disabled) {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
