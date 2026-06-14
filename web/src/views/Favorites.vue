<template>
  <div class="favorites">
    <el-card shadow="never">
      <template #header>
        <span>我的收藏</span>
      </template>

      <el-empty v-if="favorites.length === 0" description="暂无收藏商品" />
      
      <div v-else class="favorites-list">
        <el-card
          v-for="item in favorites"
          :key="item.id"
          class="favorite-item"
          shadow="hover"
        >
          <div class="favorite-content" @click="goToDetail(item.id)">
            <img
              :src="item.mainImage || item.imageUrl || item.cover || 'https://via.placeholder.com/200x200'"
              :alt="item.name"
              class="product-image"
            />
            <div class="product-info">
              <h3 class="product-name">{{ item.name }}</h3>
              <p class="product-description">{{ item.description }}</p>
              <div class="product-meta">
                <span class="product-price">¥{{ item.price?.toFixed(2) || '0.00' }}</span>
                <span class="product-sales">已售 {{ item.salesCount || 0 }}</span>
              </div>
            </div>
          </div>
          <div class="product-actions">
            <el-button type="danger" @click.stop="handleRemove(item)">
              取消收藏
            </el-button>
            <el-button type="primary" @click.stop="goToDetail(item.id)">
              查看详情
            </el-button>
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getFavoriteProducts, removeFavorite } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const favorites = ref([])

const fetchFavorites = async () => {
  try {
    const res = await getFavoriteProducts(userStore.userId)
    favorites.value = res.data || []
  } catch (error) {
    console.error('获取收藏失败:', error)
    ElMessage.error('获取收藏列表失败')
  }
}

const handleRemove = async (item) => {
  try {
    await ElMessageBox.confirm('确定取消收藏该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await removeFavorite(userStore.userId, item.id)
    ElMessage.success('取消收藏成功')
    fetchFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
  }
}

const goToDetail = (id) => {
  router.push({ name: 'ProductDetail', params: { id } })
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites {
  padding: 20px 0;
}

.favorites-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.favorite-item {
  cursor: pointer;
  transition: all 0.3s;
}

.favorite-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.favorite-content {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.product-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-description {
  color: #999;
  font-size: 14px;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.product-sales {
  font-size: 12px;
  color: #999;
}

.product-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>