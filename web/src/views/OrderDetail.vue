<template>
  <div class="order-detail" v-loading="loading">
    <el-page-header @back="goBack" content="订单详情" />
    
    <el-card class="detail-card" shadow="never" v-if="order">
      <div class="order-status-section">
        <el-icon :size="48" class="status-icon"><CircleCheck /></el-icon>
        <h2>{{ getStatusText(order.status) }}</h2>
        <p>{{ getStatusTip(order.status) }}</p>
      </div>

      <el-divider />

      <!-- 收货地址 -->
      <div class="section">
        <h3>收货信息</h3>
        <div class="address-info">
          <p><strong>{{ order.receiverName }}</strong> {{ order.receiverPhone }}</p>
          <p>{{ order.receiverProvince }}{{ order.receiverCity }}{{ order.receiverDistrict }}{{ order.receiverDetail }}</p>
        </div>
      </div>

      <el-divider />

      <!-- 商品清单 -->
      <div class="section">
        <h3>商品信息</h3>
        <div class="order-items">
          <div v-for="item in order.items" :key="item.id" class="order-item">
            <img :src="item.productImage || item.mainImage || item.imageUrl || 'https://via.placeholder.com/80x80'" :alt="item.productName" />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
              <p>规格: {{ item.spec || '默认' }}</p>
            </div>
            <div class="item-price">¥{{ item.price?.toFixed(2) || '0.00' }}</div>
            <div class="item-quantity">x{{ item.quantity }}</div>
            <div class="item-subtotal">¥{{ item.totalPrice?.toFixed(2) || '0.00' }}</div>
          </div>
        </div>
      </div>

      <el-divider />

      <!-- 订单信息 -->
      <div class="section">
        <h3>订单信息</h3>
        <div class="info-row">
          <span class="label">订单编号</span>
          <span>{{ order.orderNo }}</span>
        </div>
        <div class="info-row">
          <span class="label">下单时间</span>
          <span>{{ order.createTime }}</span>
        </div>
        <div class="info-row" v-if="order.remark">
          <span class="label">订单备注</span>
          <span>{{ order.remark }}</span>
        </div>
      </div>

      <el-divider />

      <!-- 金额信息 -->
      <div class="section">
        <h3>支付信息</h3>
        <div class="amount-row">
          <span>商品总额</span>
          <span>¥{{ order.totalAmount?.toFixed(2) || '0.00' }}</span>
        </div>
        <div class="amount-row total">
          <span>应付金额</span>
          <span class="price">¥{{ order.totalAmount?.toFixed(2) || '0.00' }}</span>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-section" v-if="showActions">
        <template v-if="order.status === 'PENDING_PAYMENT'">
          <el-button type="primary" size="large" @click="payOrder">立即付款</el-button>
          <el-button size="large" @click="cancelOrder">取消订单</el-button>
        </template>
        <template v-else-if="order.status === 'SHIPPED'">
          <el-button type="primary" size="large" @click="confirmOrder">确认收货</el-button>
        </template>
        <template v-else-if="order.status === 'COMPLETED'">
          <el-button type="primary" size="large" @click="applyRefund">申请退款</el-button>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, payOrder, cancelOrder, confirmOrder, applyRefund } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { CircleCheck } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const order = ref(null)
const loading = ref(false)

const showActions = computed(() => {
  const actionableStatus = ['PENDING_PAYMENT', 'SHIPPED', 'COMPLETED']
  return actionableStatus.includes(order.value?.status)
})

const getStatusText = (status) => {
  const statusMap = {
    'PENDING_PAYMENT': '等待付款',
    'PENDING_SHIPMENT': '等待发货',
    'SHIPPED': '等待收货',
    'COMPLETED': '交易完成',
    'CANCELLED': '已取消',
    'REFUNDING': '退款中',
    'REFUNDED': '已退款'
  }
  return statusMap[status] || status
}

const getStatusTip = (status) => {
  const tipMap = {
    'PENDING_PAYMENT': '请尽快完成支付',
    'PENDING_SHIPMENT': '商家正在准备发货',
    'SHIPPED': '商品已发出，请注意查收',
    'COMPLETED': '感谢您的购买',
    'CANCELLED': '订单已取消',
    'REFUNDING': '退款处理中',
    'REFUNDED': '退款已完成'
  }
  return tipMap[status] || ''
}

const fetchOrder = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id, userStore.userId)
    order.value = res.data
  } catch (error) {
    ElMessage.error('获取订单详情失败')
    order.value = getMockOrder()
  } finally {
    loading.value = false
  }
}

const getMockOrder = () => {
  return {
    id: 1,
    orderNo: 'ORD202401010001',
    status: 'PENDING_PAYMENT',
    totalAmount: 299,
    receiverName: '张三',
    receiverPhone: '13800138000',
    receiverProvince: '北京市',
    receiverCity: '北京市',
    receiverDistrict: '朝阳区',
    receiverDetail: '某某街道123号',
    remark: '请尽快发货',
    createTime: '2024-01-01 12:00:00',
    items: [
      { id: 1, productName: '时尚连衣裙', price: 299, quantity: 1, subtotal: 299, spec: 'M码', imageUrl: 'https://via.placeholder.com/80x80/409EFF/FFFFFF?text=Dress' }
    ]
  }
}

const goBack = () => {
  router.back()
}

const handlePayOrder = async () => {
  try {
    await ElMessageBox.confirm('确认付款？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await payOrder(order.value.id, userStore.userId)
    ElMessage.success('付款成功')
    fetchOrder()
  } catch {
    // 取消
  }
}

const handleCancelOrder = async () => {
  try {
    await ElMessageBox.confirm('确定取消订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(order.value.id, userStore.userId)
    ElMessage.success('订单已取消')
    fetchOrder()
  } catch {
    // 取消
  }
}

const handleConfirmOrder = async () => {
  try {
    await ElMessageBox.confirm('确认收货？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await confirmOrder(order.value.id, userStore.userId)
    ElMessage.success('确认收货成功')
    fetchOrder()
  } catch {
    // 取消
  }
}

const handleApplyRefund = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入退款原因', '申请退款', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入退款原因'
    })
    await applyRefund(order.value.id, userStore.userId, { reason: value })
    ElMessage.success('申请退款成功')
    fetchOrder()
  } catch {
    // 取消
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<style scoped>
.order-detail {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-card {
  margin-top: 16px;
}

.order-status-section {
  text-align: center;
  padding: 24px;
}

.status-icon {
  color: #67c23a;
}

.order-status-section h2 {
  margin: 16px 0 8px;
  font-size: 24px;
  color: #333;
}

.order-status-section p {
  margin: 0;
  color: #999;
}

.section {
  padding: 0 16px;
}

.section h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: #333;
}

.address-info p {
  margin: 8px 0;
  color: #666;
}

.order-items {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.order-item:last-child {
  border-bottom: none;
}

.order-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.item-info {
  flex: 1;
}

.item-info h4 {
  margin: 0 0 8px;
  font-size: 14px;
}

.item-info p {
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

.info-row {
  display: flex;
  margin-bottom: 12px;
}

.info-row .label {
  width: 100px;
  color: #999;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 16px;
}

.amount-row.total {
  font-size: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.amount-row.total .price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 28px;
}

.action-section {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 24px;
}
</style>
