<template>
  <div class="cart-page">
    <TopNavBar />

    <main class="cart-main">
      <h1 class="page-title">我的购物车</h1>

      <div class="cart-content" v-if="displayItems.length > 0">
        <div class="cart-header">
          <label class="select-all">
            <input type="checkbox" v-model="selectAll" @change="handleSelectAll" />
            全选
          </label>
          <span class="header-item">商品</span>
          <span class="header-item">单价</span>
          <span class="header-item">数量</span>
          <span class="header-item">小计</span>
          <span class="header-item">操作</span>
        </div>

        <div class="cart-list">
          <div
            v-for="item in displayItems"
            :key="item.id"
            :class="['cart-item', { selected: item.selected }]"
          >
            <label class="item-select">
              <input
                type="checkbox"
                v-model="item.selected"
                @change="updateSelectAll"
              />
            </label>
            <div class="item-product">
              <img :src="item.image" :alt="item.name" class="item-image" />
              <div class="item-info">
                <h3 class="item-name">{{ item.name }}</h3>
                <p class="item-sku">{{ item.sku || '默认规格' }}</p>
              </div>
            </div>
            <div class="item-price">¥{{ item.price }}</div>
            <div class="item-quantity">
              <button @click="decreaseQty(item)">-</button>
              <input type="number" v-model="item.quantity" min="1" @change="updateQuantity(item)" />
              <button @click="item.quantity++; updateQuantity(item)">+</button>
            </div>
            <div class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
            <div class="item-action">
              <button class="delete-btn" @click="removeItem(item)">删除</button>
            </div>
          </div>
        </div>

        <div class="cart-footer">
          <div class="footer-left">
            <label class="select-all">
              <input type="checkbox" v-model="selectAll" @change="handleSelectAll" />
              全选
            </label>
            <button class="clear-btn" @click="clearSelected">清空已选</button>
          </div>
          <div class="footer-right">
            <div class="total-info">
              <span class="total-label">已选 {{ selectedCount }} 件商品，总计：</span>
              <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
            </div>
            <button class="checkout-btn" @click="handleCheckout" :disabled="selectedCount === 0">
              去结算
            </button>
          </div>
        </div>
      </div>

      <div class="empty-cart" v-else>
        <div class="empty-icon">🛒</div>
        <h2>购物车是空的</h2>
        <p>快去挑选心仪的商品吧</p>
        <button class="go-shopping-btn" @click="$router.push('/')">去购物</button>
      </div>
    </main>

    <FooterSection />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import TopNavBar from '@/components/TopNavBar.vue'
import FooterSection from '@/components/FooterSection.vue'
import { useCartStore } from '@/stores/cart'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()

const selectAll = ref(false)

// 从 store 获取购物车数据
const cartItems = computed(() => {
  if (!cartStore.cartList || !cartStore.cartList.items) {
    return []
  }
  return cartStore.cartList.items.map(item => ({
    id: item.id || item.cartItemId,
    name: item.productName || item.name,
    price: item.price || 0,
    quantity: item.quantity || 1,
    image: item.mainImage || item.imageUrl || item.image || 'https://via.placeholder.com/100x100',
    sku: item.spec || item.sku || '默认规格',
    selected: item.selected || false
  }))
})

const displayItems = ref([])

const selectedCount = computed(() => {
  return displayItems.value.filter(item => item.selected).length
})

const totalPrice = computed(() => {
  return displayItems.value
    .filter(item => item.selected)
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const handleSelectAll = () => {
  displayItems.value.forEach(item => {
    item.selected = selectAll.value
  })
  // 调用 store 的全选功能
  if (cartStore.cartList) {
    cartStore.toggleAll(selectAll.value)
  }
}

const updateSelectAll = () => {
  selectAll.value = displayItems.value.every(item => item.selected)
}

const decreaseQty = async (item) => {
  if (item.quantity > 1) {
    item.quantity--
    await updateQuantity(item)
  }
}

const updateQuantity = async (item) => {
  if (item.quantity < 1) item.quantity = 1
  // 调用 store 更新数量
  try {
    await cartStore.updateQuantity(item.id, item.quantity)
  } catch (error) {
    console.error('更新数量失败:', error)
  }
}

const removeItem = async (item) => {
  if (confirm('确定要删除该商品吗？')) {
    try {
      await cartStore.removeItem(item.id)
      displayItems.value = displayItems.value.filter(i => i.id !== item.id)
      ElMessage.success('删除成功')
    } catch (error) {
      console.error('删除失败:', error)
      // 即使API失败也从本地移除
      displayItems.value = displayItems.value.filter(i => i.id !== item.id)
    }
  }
}

const clearSelected = async () => {
  const selected = displayItems.value.filter(item => item.selected)
  if (selected.length === 0) return
  if (confirm(`确定要清空已选的 ${selected.length} 件商品吗？`)) {
    for (const item of selected) {
      try {
        await cartStore.removeItem(item.id)
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
    displayItems.value = displayItems.value.filter(item => !item.selected)
    updateSelectAll()
    ElMessage.success('已清空所选商品')
  }
}

const handleCheckout = () => {
  const selectedItems = displayItems.value.filter(item => item.selected)
  if (selectedItems.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  router.push('/checkout')
}

// 加载购物车数据
const loadCartData = async () => {
  try {
    await cartStore.fetchCartList()
    if (cartStore.cartList && cartStore.cartList.items && cartStore.cartList.items.length > 0) {
      displayItems.value = cartItems.value
    } else {
      displayItems.value = []
    }
  } catch (error) {
    console.error('获取购物车数据失败:', error)
    displayItems.value = []
  }
}

onMounted(() => {
  loadCartData()
})

// 监听 store 数据变化
watch(() => cartStore.cartList, (newVal) => {
  if (newVal && newVal.items && newVal.items.length > 0) {
    displayItems.value = cartItems.value
  }
}, { deep: true })
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: var(--bg-color);
}

.cart-main {
  width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: var(--text-primary);
  margin-bottom: 20px;
}

.cart-content {
  background: #fff;
  border-radius: var(--radius-medium);
  overflow: hidden;
}

.cart-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background: var(--bg-light);
  font-size: 13px;
  color: var(--text-secondary);
}

.select-all {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.select-all input {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.header-item {
  flex: 1;
  text-align: center;
}

.header-item:first-of-type {
  flex: 2;
  text-align: left;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
  transition: background var(--transition-fast);
}

.cart-item.selected {
  background: #fff9f5;
}

.item-select input {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.item-product {
  flex: 2;
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: var(--radius-small);
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 14px;
  color: var(--text-primary);
  margin-bottom: 8px;
  line-height: 1.4;
}

.item-sku {
  font-size: 12px;
  color: var(--text-light);
}

.item-price {
  flex: 1;
  text-align: center;
  font-size: 14px;
  color: var(--text-primary);
}

.item-quantity {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-quantity button {
  width: 28px;
  height: 28px;
  background: var(--bg-light);
  border-radius: var(--radius-small);
  font-size: 14px;
  cursor: pointer;
  transition: background var(--transition-fast);
}

.item-quantity button:hover {
  background: var(--border-color);
}

.item-quantity input {
  width: 50px;
  height: 28px;
  text-align: center;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-small);
  margin: 0 8px;
  font-size: 14px;
}

.item-subtotal {
  flex: 1;
  text-align: center;
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
}

.item-action {
  flex: 1;
  text-align: center;
}

.delete-btn {
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: color var(--transition-fast);
}

.delete-btn:hover {
  color: var(--primary-color);
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: var(--bg-light);
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.clear-btn {
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.clear-btn:hover {
  color: var(--primary-color);
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.total-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.total-price {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
}

.checkout-btn {
  padding: 12px 40px;
  background: var(--primary-color);
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  border-radius: var(--radius-round);
  cursor: pointer;
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.checkout-btn:hover:not(:disabled) {
  transform: scale(1.02);
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
}

.checkout-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.empty-cart {
  text-align: center;
  padding: 100px 0;
  background: #fff;
  border-radius: var(--radius-medium);
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-cart h2 {
  font-size: 20px;
  color: var(--text-primary);
  margin-bottom: 10px;
}

.empty-cart p {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.go-shopping-btn {
  padding: 12px 40px;
  background: var(--primary-color);
  color: #fff;
  font-size: 14px;
  border-radius: var(--radius-round);
  cursor: pointer;
}
</style>
