<template>
  <div class="checkout">
    <el-card shadow="never">
      <template #header>
        <span>确认订单</span>
      </template>

      <div v-loading="loading">
        <!-- 收货地址 -->
        <div class="section">
          <h3>收货地址</h3>
          <el-radio-group v-model="selectedAddressId" v-if="addresses.length > 0">
            <el-radio v-for="addr in addresses" :key="addr.id" :label="addr.id" class="address-item">
              <div class="address-info">
                <span class="name">{{ addr.receiverName }}</span>
                <span class="phone">{{ addr.phone }}</span>
                <span class="address">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</span>
                <el-tag v-if="addr.isDefault" size="small" type="success">默认</el-tag>
              </div>
            </el-radio>
          </el-radio-group>
          <div v-else class="no-address">
            <el-empty description="暂无收货地址" />
            <el-button type="primary" @click="goToAddAddress">添加收货地址</el-button>
          </div>
        </div>

        <!-- 商品清单 -->
        <div class="section">
          <h3>商品清单</h3>
          <div class="checkout-items">
            <div v-for="item in checkoutItems" :key="item.id" class="checkout-item">
              <img :src="item.mainImage || item.productImage || item.imageUrl || 'https://via.placeholder.com/80x80'" :alt="item.productName" />
              <div class="item-detail">
                <h4>{{ item.productName }}</h4>
                <p>规格: {{ item.spec || '默认' }}</p>
              </div>
              <div class="item-price">¥{{ item.price?.toFixed(2) || '0.00' }}</div>
              <div class="item-quantity">x{{ item.quantity }}</div>
              <div class="item-subtotal">¥{{ item.subtotal?.toFixed(2) || '0.00' }}</div>
            </div>
          </div>
        </div>

        <!-- 订单备注 -->
        <div class="section">
          <h3>订单备注</h3>
          <el-input
            v-model="remark"
            type="textarea"
            :rows="3"
            placeholder="选填，可以告诉卖家您的特殊需求"
          />
        </div>

        <!-- 结算 -->
        <div class="checkout-summary">
          <div class="summary-row">
            <span>商品总额</span>
            <span>¥{{ totalAmount?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="summary-row total">
            <span>应付金额</span>
            <span class="price">¥{{ totalAmount?.toFixed(2) || '0.00' }}</span>
          </div>
          <el-button type="primary" size="large" :loading="submitting" @click="handleCheckout">
            提交订单
          </el-button>
        </div>
      </div>
    </el-card>

    <LoginModal 
      v-model:visible="showLoginModal" 
      title="请登录后下单"
      @login-success="handleLoginSuccess"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { createOrder } from '@/api/order'
import { getAddresses } from '@/api/address'
import { getCartList } from '@/api/cart'
import { ElMessage } from 'element-plus'
import LoginModal from '@/components/LoginModal.vue'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const addresses = ref([])
const selectedAddressId = ref(null)
const remark = ref('')
const showLoginModal = ref(false)
const cartList = ref(null)

const getUserId = () => {
  return parseInt(localStorage.getItem('userId') || '1')
}

const isLoggedIn = computed(() => {
  return !!localStorage.getItem('token')
})

const checkoutItems = computed(() => {
  return cartList.value?.items?.filter(item => item.selected) || []
})

const totalAmount = computed(() => {
  return checkoutItems.value.reduce((sum, item) => sum + item.subtotal, 0)
})

const fetchCartList = async () => {
  try {
    const res = await getCartList(getUserId())
    cartList.value = res.data
  } catch (error) {
    console.error('获取购物车失败:', error)
    cartList.value = { items: [] }
  }
}

const fetchAddresses = async () => {
  loading.value = true
  try {
    const res = await getAddresses(getUserId())
    addresses.value = res.data || []
    if (addresses.value.length > 0) {
      const defaultAddr = addresses.value.find(a => a.isDefault) || addresses.value[0]
      selectedAddressId.value = defaultAddr.id
    }
  } catch (error) {
    ElMessage.error('获取地址失败')
    addresses.value = getMockAddresses()
    selectedAddressId.value = 1
  } finally {
    loading.value = false
  }
}

const getMockAddresses = () => {
  return [
    { id: 1, receiverName: '张三', phone: '13800138000', province: '北京市', city: '北京市', district: '朝阳区', detail: '某某街道123号', isDefault: true }
  ]
}

const handleCheckout = () => {
  if (!isLoggedIn.value) {
    showLoginModal.value = true
    return
  }
  submitOrder()
}

const handleLoginSuccess = async () => {
  await fetchAddresses()
  await fetchCartList()
}

const goToAddAddress = () => {
  router.push('/profile#address')
}

const submitOrder = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  if (checkoutItems.value.length === 0) {
    ElMessage.warning('请选择商品')
    return
  }

  submitting.value = true
  try {
    const orderItems = checkoutItems.value.map(item => ({
      productId: item.productId,
      quantity: item.quantity,
      spec: item.spec
    }))

    const res = await createOrder({
      userId: getUserId(),
      addressId: selectedAddressId.value,
      items: orderItems,
      remark: remark.value
    })

    ElMessage.success('下单成功')
    await fetchCartList()
    router.push({ name: 'OrderDetail', params: { id: res.data.id } })
  } catch (error) {
    ElMessage.error('下单失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCartList()
  fetchAddresses()
})
</script>

<style scoped>
.section {
  margin-bottom: 32px;
}

.section h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: #333;
}

.address-item {
  display: block;
  margin-bottom: 12px;
}

.address-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.address-info .name {
  font-weight: bold;
}

.address-info .phone {
  color: #666;
}

.address-info .address {
  flex: 1;
}

.no-address {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 0;
}

.no-address .el-empty {
  margin-bottom: 16px;
}

.checkout-items {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.checkout-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.checkout-item:last-child {
  border-bottom: none;
}

.checkout-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.item-detail {
  flex: 1;
}

.item-detail h4 {
  margin: 0 0 8px;
  font-size: 14px;
}

.item-detail p {
  margin: 0;
  color: #999;
  font-size: 12px;
}

.item-price,
.item-quantity,
.item-subtotal {
  width: 100px;
  text-align: center;
}

.item-subtotal {
  color: #f56c6c;
  font-weight: bold;
}

.checkout-summary {
  padding: 24px;
  background: #f5f7fa;
  border-radius: 8px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 16px;
}

.summary-row.total {
  font-size: 20px;
  padding-top: 16px;
  border-top: 1px solid #ddd;
}

.summary-row.total .price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 28px;
}

.checkout-summary .el-button {
  width: 100%;
  margin-top: 16px;
}
</style>