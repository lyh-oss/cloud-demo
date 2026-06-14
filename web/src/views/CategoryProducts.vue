<template>
  <div class="category-products">
    <el-card shadow="never">
      <template #header>
        <div class="category-header">
          <h2>{{ categoryName }}</h2>
          <span class="product-count">共 {{ total }} 件商品</span>
        </div>
      </template>

      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
      </div>

      <el-empty v-else-if="products.length === 0" description="该分类暂无商品" />

      <div v-else class="products-grid">
        <ProductCard
          v-for="product in products"
          :key="product.id || product.productId"
          :product="product"
        />
      </div>

      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getProductsByCategory } from '@/api/product'
import { getCategoryById } from '@/api/category'
import ProductCard from '@/components/ProductCard.vue'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const products = ref([])
const categoryName = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchProducts = async () => {
  const categoryId = route.params.id
  if (!categoryId) return

  loading.value = true
  try {
    const res = await getProductsByCategory(categoryId, currentPage.value, pageSize.value)
    console.log('分类商品数据:', res.data)
    
    // Spring Data JPA Page 对象结构
    if (res.data && Array.isArray(res.data.content)) {
      products.value = res.data.content
      total.value = res.data.totalElements || res.data.content.length
    } else if (Array.isArray(res.data)) {
      products.value = res.data
      total.value = res.data.length
    } else if (res.data?.records) {
      products.value = res.data.records
      total.value = res.data.total || res.data.records.length
    } else {
      console.error('未知的数据格式:', res.data)
      products.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取商品失败:', error)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCategoryName = async () => {
  const categoryId = route.params.id
  if (!categoryId) return

  try {
    const res = await getCategoryById(categoryId)
    categoryName.value = res.data?.name || '商品列表'
  } catch (error) {
    console.error('获取分类名称失败:', error)
    categoryName.value = '商品列表'
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchProducts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(() => route.params.id, (newId) => {
  if (newId) {
    currentPage.value = 1
    fetchProducts()
    fetchCategoryName()
  }
})

onMounted(() => {
  fetchProducts()
  fetchCategoryName()
})
</script>

<style scoped>
.category-products {
  padding: 20px 0;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.product-count {
  color: #999;
  font-size: 14px;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
