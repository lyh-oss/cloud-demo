<template>
  <div class="product-detail" v-loading="loading">
    <el-card shadow="never">
      <el-row :gutter="40" v-if="product">
        <el-col :span="12">
          <div class="product-image">
            <img :src="product.mainImage || product.imageUrl || 'https://picsum.photos/500/500?random=' + product.id" :alt="product.name" />
          </div>
        </el-col>
        <el-col :span="12">
          <h1 class="product-name">{{ product.name }}</h1>
          <p class="product-desc">{{ product.description }}</p>
          <div class="product-price">
            <span class="price-label">价格</span>
            <span class="price">¥{{ product.price?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="product-info-row">
            <span class="label">销量</span>
            <span>{{ product.salesCount || 0 }}</span>
          </div>
          <div class="product-info-row">
            <span class="label">库存</span>
            <span>{{ product.stock || 0 }}</span>
          </div>

          <div class="quantity-section">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 999" />
          </div>

          <div class="action-buttons">
            <el-button type="primary" size="large" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">
              <el-icon><Money /></el-icon>
              立即购买
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="detail-section" shadow="never">
      <template #header>
        <span>商品详情</span>
      </template>
      <div class="detail-content">
        <p>{{ product?.description || '暂无详细描述' }}</p>
      </div>
    </el-card>

    <el-card class="evaluation-section" shadow="never">
      <template #header>
        <div class="evaluation-header">
          <span>商品评价</span>
          <span class="evaluation-count">共 {{ evaluationCount }} 条评价</span>
        </div>
      </template>

      <div v-if="isLoggedIn" class="evaluation-form">
        <h4>发表评价</h4>
        <div class="rating-section">
          <span>评分：</span>
          <el-rate v-model="newEvaluation.rating" allow-half />
        </div>
        <el-input
          v-model="newEvaluation.content"
          type="textarea"
          :rows="3"
          placeholder="请输入您的评价..."
          maxlength="500"
          show-word-limit
        />
        <div class="image-upload-section">
          <span>上传图片：</span>
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="imageFileList"
            list-type="picture-card"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </div>
        <el-button type="primary" @click="submitEvaluation" :loading="submitting">
          提交评价
        </el-button>
      </div>
      <div v-else class="login-tip">
        <el-link type="primary" @click="$router.push('/login')">登录</el-link>后可发表评价
      </div>

      <el-divider />

      <div class="evaluation-list" v-if="evaluations.length > 0">
        <div v-for="item in evaluations" :key="item.id" class="evaluation-item">
          <div class="evaluation-user">
            <span class="user-name">{{ item.userName || '匿名用户' }}</span>
            <el-rate :model-value="item.rating" disabled show-score />
          </div>
          <div class="evaluation-content">{{ item.content }}</div>
          <div class="evaluation-images" v-if="item.images && item.images.length > 0">
            <img
              v-for="(img, idx) in item.images"
              :key="idx"
              :src="img"
              class="evaluation-image"
              @click="previewImage(img)"
            />
          </div>
          <div class="evaluation-time">{{ formatTime(item.createdAt) }}</div>
        </div>
        <div class="load-more" v-if="hasMoreEvaluations">
          <el-button @click="loadMoreEvaluations">加载更多</el-button>
        </div>
      </div>
      <el-empty v-else description="暂无评价，快来发表第一评价吧！" />
    </el-card>

    <el-image-viewer v-if="previewVisible" @close="previewVisible = false" :url-list="[previewImageUrl]" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductById } from '@/api/product'
import { getProductEvaluations, createEvaluation } from '@/api/evaluation'
import { useCartStore } from '@/stores/cart'
import { ShoppingCart, Money, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { mockProducts } from '@/api/mock'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const product = ref(null)
const loading = ref(false)
const quantity = ref(1)

const evaluations = ref([])
const evaluationCount = ref(0)
const evaluationPage = ref(1)
const hasMoreEvaluations = ref(false)
const newEvaluation = ref({
  rating: 5,
  content: ''
})
const imageFileList = ref([])
const submitting = ref(false)
const previewVisible = ref(false)
const previewImageUrl = ref('')

const isLoggedIn = computed(() => {
  return !!localStorage.getItem('token') && !!localStorage.getItem('userId')
})

const getUserId = () => {
  return parseInt(localStorage.getItem('userId') || '0')
}

const fetchProduct = async () => {
  loading.value = true
  try {
    const res = await getProductById(route.params.id)
    product.value = res.data
  } catch (error) {
    ElMessage.error('获取商品详情失败')
    product.value = mockProducts.find(p => p.id === parseInt(route.params.id)) || mockProducts[0]
  } finally {
    loading.value = false
  }
}

const fetchEvaluations = async () => {
  try {
    const res = await getProductEvaluations(route.params.id, evaluationPage.value, 10)
    const data = res.data
    if (data && data.content) {
      evaluations.value = data.content.map(item => ({
        ...item,
        images: item.images ? JSON.parse(item.images) : []
      }))
      evaluationCount.value = data.totalElements || evaluations.value.length
      hasMoreEvaluations.value = data.number < data.totalPages - 1
    }
  } catch (error) {
    console.error('获取评价失败', error)
  }
}

const loadMoreEvaluations = async () => {
  evaluationPage.value++
  try {
    const res = await getProductEvaluations(route.params.id, evaluationPage.value, 10)
    const data = res.data
    if (data && data.content) {
      const newItems = data.content.map(item => ({
        ...item,
        images: item.images ? JSON.parse(item.images) : []
      }))
      evaluations.value = [...evaluations.value, ...newItems]
      hasMoreEvaluations.value = data.number < data.totalPages - 1
    }
  } catch (error) {
    console.error('加载更多评价失败', error)
  }
}

const handleImageChange = (file, files) => {
  imageFileList.value = files
}

const submitEvaluation = async () => {
  if (!newEvaluation.value.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  if (newEvaluation.value.rating < 1) {
    ElMessage.warning('请选择评分')
    return
  }

  submitting.value = true
  try {
    const images = imageFileList.value.map(file => URL.createObjectURL(file.raw))
    await createEvaluation({
      productId: parseInt(route.params.id),
      userId: getUserId(),
      rating: newEvaluation.value.rating,
      content: newEvaluation.value.content,
      images: images
    })
    ElMessage.success('评价提交成功')
    newEvaluation.value = { rating: 5, content: '' }
    imageFileList.value = []
    evaluationPage.value = 1
    await fetchEvaluations()
  } catch (error) {
    ElMessage.error('提交评价失败')
  } finally {
    submitting.value = false
  }
}

const previewImage = (url) => {
  previewImageUrl.value = url
  previewVisible.value = true
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const addToCart = async () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const success = await cartStore.addToCart(product.value.id, quantity.value)
  if (success) {
    ElMessage.success('已加入购物车')
  } else {
    ElMessage.error('加入购物车失败')
  }
}

const buyNow = async () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const success = await cartStore.addToCart(product.value.id, quantity.value)
  if (success) {
    router.push('/cart')
  } else {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchProduct()
  fetchEvaluations()
})
</script>

<style scoped>
.product-detail {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.product-image {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 500px;
  object-fit: cover;
}

.product-name {
  font-size: 28px;
  margin: 0 0 16px;
  color: #333;
}

.product-desc {
  font-size: 16px;
  color: #666;
  margin-bottom: 24px;
  line-height: 1.6;
}

.product-price {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fff5f5;
  border-radius: 8px;
  margin-bottom: 24px;
}

.price-label {
  color: #666;
}

.price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
}

.product-info-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.product-info-row .label {
  color: #999;
  width: 60px;
}

.quantity-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 32px 0;
}

.quantity-section .label {
  color: #666;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.action-buttons .el-button {
  flex: 1;
}

.detail-section {
  margin-top: 8px;
}

.detail-content {
  line-height: 2;
  color: #666;
}

.evaluation-section {
  margin-top: 8px;
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.evaluation-count {
  color: #999;
  font-size: 14px;
}

.evaluation-form {
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
}

.evaluation-form h4 {
  margin: 0 0 16px;
  color: #333;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.rating-section span {
  color: #666;
}

.evaluation-form .el-textarea {
  margin-bottom: 16px;
}

.image-upload-section {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.image-upload-section span {
  color: #666;
  line-height: 88px;
}

.login-tip {
  padding: 16px;
  text-align: center;
  color: #999;
  background: #f9f9f9;
  border-radius: 8px;
}

.evaluation-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.evaluation-item {
  padding: 16px 0;
  border-bottom: 1px solid #eee;
}

.evaluation-item:last-child {
  border-bottom: none;
}

.evaluation-user {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-name {
  font-weight: bold;
  color: #333;
}

.evaluation-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
}

.evaluation-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.evaluation-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.2s;
}

.evaluation-image:hover {
  transform: scale(1.05);
}

.evaluation-time {
  color: #999;
  font-size: 12px;
}

.load-more {
  text-align: center;
  padding: 16px 0;
}
</style>
