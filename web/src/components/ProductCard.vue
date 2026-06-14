<template>
  <el-card class="product-card" :body-style="{ padding: '0px' }">
    <div class="product-image" @click="goToDetail">
      <SafeImage 
        :src="product.mainImage || product.imageUrl" 
        :alt="product.name"
        :width="300"
        :height="200"
        :placeholder-text="product.name"
        :placeholder-color="product.placeholderColor || '#409EFF'"
      />
      <el-button
        class="favorite-btn"
        :type="isFavorited ? 'danger' : 'default'"
        circle
        @click.stop="handleFavorite"
      >
        <el-icon><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
      </el-button>
    </div>
    <div class="product-info" @click="goToDetail">
      <h3 class="product-name">{{ product.name }}</h3>
      <p class="product-desc">{{ product.description }}</p>
      <div class="product-price">
        <span class="price">¥{{ product.price?.toFixed(2) || '0.00' }}</span>
        <span class="sales">已售 {{ product.salesCount || 0 }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { isFavorite as checkFavorite, addFavorite, removeFavorite } from '@/api/product'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import SafeImage from './SafeImage.vue'

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const userStore = useUserStore()
const isFavorited = ref(false)

const goToDetail = () => {
  router.push({ name: 'ProductDetail', params: { id: props.product.id } })
}

const checkFavoriteStatus = async () => {
  if (!userStore.isLoggedIn || !userStore.userId || !props.product?.id) {
    return
  }
  
  try {
    const res = await checkFavorite(userStore.userId, props.product.id)
    if (res.data && res.data.isFavorite !== undefined) {
      isFavorited.value = res.data.isFavorite
    }
  } catch (error) {
    console.log('检查收藏状态失败:', error)
  }
}

const handleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!props.product?.id) {
    ElMessage.error('商品信息错误')
    return
  }

  try {
    if (isFavorited.value) {
      await removeFavorite(userStore.userId, props.product.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(userStore.userId, props.product.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

onMounted(() => {
  if (!props.product?.id) {
    console.warn('ProductCard: 商品缺少ID', props.product)
  }
  checkFavoriteStatus()
})

watch(() => props.product?.id, (newId) => {
  if (newId) {
    checkFavoriteStatus()
  }
})
</script>

<style scoped>
.product-card {
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
  background: #f5f5f5;
}

.product-image img,
.product-image > div {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.favorite-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 36px;
  height: 36px;
  opacity: 0.8;
  transition: all 0.3s;
}

.favorite-btn:hover {
  opacity: 1;
  transform: scale(1.1);
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  margin: 0 0 8px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 14px;
  color: #999;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.sales {
  font-size: 12px;
  color: #999;
}
</style>
