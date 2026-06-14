<template>
  <div class="search">
    <el-card shadow="never">
      <template #header>
        <div class="search-header">
          <span>搜索结果</span>
          <el-select v-model="sortBy" placeholder="排序" @change="fetchProducts" style="width: 150px">
            <el-option label="最新上架" value="createdAt" />
            <el-option label="销量最高" value="salesCount" />
            <el-option label="价格从低到高" value="price-asc" />
            <el-option label="价格从高到低" value="price-desc" />
          </el-select>
        </div>
      </template>

      <div v-loading="loading" class="product-list">
        <el-empty v-if="products.length === 0 && !loading" description="暂无商品" />
        <el-row :gutter="20">
          <el-col v-for="product in products" :key="product.id" :xs="24" :sm="12" :md="8" :lg="6">
            <ProductCard :product="product" />
          </el-col>
        </el-row>
      </div>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchProducts"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { searchProducts } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const products = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const sortBy = ref('createdAt')

const fetchProducts = async () => {
  loading.value = true
  try {
    const { keyword, categoryId } = route.query
    let sortField = 'createdAt'
    let sortOrder = 'desc'

    if (sortBy.value === 'salesCount') {
      sortField = 'salesCount'
    } else if (sortBy.value === 'price-asc') {
      sortField = 'price'
      sortOrder = 'asc'
    } else if (sortBy.value === 'price-desc') {
      sortField = 'price'
    }

    const res = await searchProducts({
      keyword,
      categoryId,
      sortBy: sortField,
      sortOrder,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })

    products.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    ElMessage.error('搜索商品失败')
    products.value = getMockProducts()
    total.value = 4
  } finally {
    loading.value = false
  }
}

const getMockProducts = () => {
  return [
    { id: 1, name: '时尚连衣裙', price: 299, description: '时尚百搭，舒适透气', salesCount: 1234 },
    { id: 2, name: '运动鞋', price: 399, description: '轻便耐磨，舒适透气', salesCount: 2345 },
    { id: 3, name: '蓝牙耳机', price: 199, description: '高清音质，超长续航', salesCount: 3456 },
    { id: 4, name: '智能手表', price: 599, description: '健康监测，多功能', salesCount: 4567 }
  ]
}

watch(() => route.query, () => {
  currentPage.value = 1
  fetchProducts()
}, { immediate: true })

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.product-list {
  min-height: 400px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
