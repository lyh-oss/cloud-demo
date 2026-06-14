<template>
  <div class="cart">
    <el-card shadow="never">
      <template #header>
        <div class="cart-header">
          <span>购物车</span>
          <el-button type="danger" link @click="clearCart" v-if="cartItems.length > 0">清空购物车</el-button>
        </div>
      </template>

      <div v-loading="cartStore.loading">
        <el-empty v-if="cartItems.length === 0" description="购物车是空的" />
        
        <div v-else class="cart-list">
          <div class="cart-item" v-for="item in cartItems" :key="item.id">
            <el-checkbox v-model="item.selected" @change="toggleSelect(item.id)" />
            <img :src="item.mainImage || item.imageUrl || 'https://via.placeholder.com/100x100'" :alt="item.productName" class="item-image" @click="goToProduct(item.productId)" />
            <div class="item-info" @click="goToProduct(item.productId)">
              <h4>{{ item.productName }}</h4>
              <p class="spec">规格: {{ item.spec || '默认' }}</p>
            </div>
            <div class="item-price">¥{{ item.price?.toFixed(2) || '0.00' }}</div>
            <el-input-number 
              v-model="item.quantity" 
              :min="1" 
              size="small"
              @change="updateQuantity(item.id, item.quantity)"
            />
            <div class="item-subtotal">¥{{ item.subtotal?.toFixed(2) || '0.00' }}</div>
            <el-button type="danger" link @click="removeItem(item.id)">删除</el-button>
          </div>
        </div>

        <div class="cart-footer" v-if="cartItems.length > 0">
          <el-checkbox v-model="allSelected" @change="toggleAll">全选</el-checkbox>
          <div class="footer-right">
            <span>已选 <strong>{{ cartStore.selectedCount }}</strong> 件</span>
            <span class="total">合计: <strong>¥{{ cartStore.selectedTotal?.toFixed(2) || '0.00' }}</strong></span>
            <el-button type="primary" size="large" :disabled="cartStore.selectedCount === 0" @click="goToCheckout">
              结算
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()

const cartItems = computed(() => cartStore.cartList?.items || [])
const allSelected = computed({
  get: () => cartStore.isAllSelected,
  set: (val) => cartStore.toggleAll(val)
})

const toggleSelect = (itemId) => {
  cartStore.toggleSelect(itemId)
}

const updateQuantity = (itemId, quantity) => {
  cartStore.updateQuantity(itemId, quantity)
}

const removeItem = async (itemId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const success = await cartStore.removeItem(itemId)
    if (success) {
      ElMessage.success('删除成功')
    }
  } catch {
    // 取消
  }
}

const toggleAll = (selected) => {
  cartStore.toggleAll(selected)
}

const clearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('清空成功')
  } catch {
    // 取消
  }
}

const goToProduct = (productId) => {
  router.push({ name: 'ProductDetail', params: { id: productId } })
}

const goToCheckout = () => {
  router.push('/checkout')
}

onMounted(() => {
  cartStore.fetchCartList()
})
</script>

<style scoped>
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.item-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
}

.item-info {
  flex: 1;
  cursor: pointer;
}

.item-info h4 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #333;
}

.item-info .spec {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.item-price,
.item-subtotal {
  width: 120px;
  text-align: center;
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-top: 24px;
  border-top: 1px solid #ebeef5;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.total {
  font-size: 18px;
}

.total strong {
  font-size: 24px;
  color: #f56c6c;
}
</style>
