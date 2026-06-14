<template>
  <div class="home">
    <h1>欢迎来到 Cloud 商城</h1>
    <p>这是首页内容</p>
    <el-row :gutter="20">
      <el-col v-for="product in products" :key="product.id" :xs="24" :sm="12" :md="8" :lg="6">
        <ProductCard :product="product" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import ProductCard from '@/components/ProductCard.vue'

const products = ref([])

onMounted(() => {
  console.log('Home mounted')
  products.value = [
    { id: 1, name: '时尚连衣裙', price: 299, description: '时尚百搭', salesCount: 1234, imageUrl: '', placeholderColor: '#409EFF' },
    { id: 2, name: '运动鞋', price: 399, description: '轻便耐磨', salesCount: 2345, imageUrl: '', placeholderColor: '#67C23A' },
    { id: 3, name: '蓝牙耳机', price: 199, description: '高清音质', salesCount: 3456, imageUrl: '', placeholderColor: '#E6A23C' },
    { id: 4, name: '智能手表', price: 599, description: '健康监测', salesCount: 4567, imageUrl: '', placeholderColor: '#F56C6C' }
  ]
})
</script>

<style scoped>
.home {
  padding: 20px;
}

.home h1 {
  color: #409eff;
  margin-bottom: 16px;
}
</style>