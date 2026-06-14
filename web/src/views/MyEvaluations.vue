<template>
  <div class="my-evaluations">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span>我的评价</span>
          <el-button type="primary" link @click="$router.push('/')">
            <el-icon><ArrowLeft /></el-icon>
            返回首页
          </el-button>
        </div>
      </template>

      <div v-loading="loading">
        <div v-if="evaluations.length > 0" class="evaluation-list">
          <div v-for="item in evaluations" :key="item.id" class="evaluation-card">
            <div class="card-header">
              <div class="product-info" @click="goToProduct(item.productId)">
                <img :src="item.productImage || 'https://picsum.photos/100/100'" class="product-image" />
                <div class="product-detail">
                  <h4>{{ item.productName || '商品' }}</h4>
                  <span class="product-price">¥{{ item.price?.toFixed(2) || '0.00' }}</span>
                </div>
              </div>
              <el-rate :model-value="item.rating" disabled show-score />
            </div>
            <div class="card-content">
              <p class="evaluation-text">{{ item.content }}</p>
              <div class="evaluation-images" v-if="item.images && item.images.length > 0">
                <img
                  v-for="(img, idx) in item.images"
                  :key="idx"
                  :src="img"
                  class="evaluation-image"
                  @click="previewImage(img)"
                />
              </div>
            </div>
            <div class="card-footer">
              <span class="evaluation-time">{{ formatTime(item.createdAt) }}</span>
              <el-button type="danger" link @click="handleDelete(item.id)">
                删除评价
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评价记录" />

        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="fetchUserEvaluations"
          />
        </div>
      </div>
    </el-card>

    <el-image-viewer v-if="previewVisible" @close="previewVisible = false" :url-list="[previewImageUrl]" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getUserEvaluations, deleteEvaluation } from '@/api/evaluation'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const evaluations = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const previewVisible = ref(false)
const previewImageUrl = ref('')

const isLoggedIn = computed(() => {
  return !!localStorage.getItem('token') && !!localStorage.getItem('userId')
})

const getUserId = () => {
  return parseInt(localStorage.getItem('userId') || '0')
}

const fetchUserEvaluations = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const res = await getUserEvaluations(getUserId(), currentPage.value, pageSize.value)
    const data = res.data
    if (data && data.content) {
      evaluations.value = data.content.map(item => ({
        ...item,
        images: item.images ? JSON.parse(item.images) : []
      }))
      total.value = data.totalElements || 0
    }
  } catch (error) {
    console.error('获取评价列表失败', error)
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteEvaluation(id, getUserId())
    ElMessage.success('评价已删除')
    await fetchUserEvaluations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

const previewImage = (url) => {
  previewImageUrl.value = url
  previewVisible.value = true
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  fetchUserEvaluations()
})
</script>

<style scoped>
.my-evaluations {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.evaluation-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.evaluation-card {
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  transition: box-shadow 0.3s;
}

.evaluation-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.product-info {
  display: flex;
  gap: 12px;
  cursor: pointer;
}

.product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.product-detail h4 {
  margin: 0 0 4px;
  font-size: 14px;
  color: #333;
}

.product-price {
  color: #f56c6c;
  font-size: 14px;
}

.card-content {
  margin-bottom: 12px;
}

.evaluation-text {
  color: #666;
  line-height: 1.6;
  margin: 0 0 12px;
}

.evaluation-images {
  display: flex;
  gap: 8px;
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

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}

.evaluation-time {
  color: #999;
  font-size: 12px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
