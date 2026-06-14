<template>
  <div class="orders">
    <el-card shadow="never">
      <template #header>
        <div class="order-actions-header">
          <el-tabs v-model="activeTab" @tab-change="fetchOrders">
            <el-tab-pane label="全部" name="" />
            <el-tab-pane label="待支付" name="pending_pay" />
            <el-tab-pane label="待发货" name="pending_deliver" />
            <el-tab-pane label="待收货" name="pending_receive" />
            <el-tab-pane label="已完成" name="completed" />
            <el-tab-pane label="已取消" name="cancelled" />
          </el-tabs>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
        
        <div v-else class="order-list">
          <div v-for="order in orders" :key="order.id" class="order-card">
            <div class="order-header">
              <span class="order-no">订单号: {{ order.orderNo }}</span>
              <span class="order-status">{{ getStatusText(order.status) }}</span>
            </div>
            <div class="order-items" @click="goToDetail(order.id)">
              <div v-for="item in order.items?.slice(0, 2)" :key="item.id" class="order-item">
                <img :src="item.productImage || item.mainImage || item.imageUrl || 'https://picsum.photos/80/80'" :alt="item.productName" />
                <div class="item-info">
                  <h4>{{ item.productName }}</h4>
                  <p>x{{ item.quantity }}</p>
                </div>
                <div class="item-price">¥{{ item.price?.toFixed(2) || '0.00' }}</div>
              </div>
              <div v-if="order.items?.length > 2" class="more-items">
                等共 {{ order.items.length }} 件商品
              </div>
            </div>
            <div class="order-footer">
              <span class="order-total">
                订单金额: <strong>¥{{ order.totalAmount?.toFixed(2) || '0.00' }}</strong>
              </span>
              <div class="order-actions">
                <el-button type="primary" link @click="goToDetail(order.id)">查看详情</el-button>
                <template v-if="order.status === 'pending_pay'">
                  <el-button type="primary" @click="handlePayOrder(order.id)">支付</el-button>
                  <el-button type="danger" @click="handleCancelOrder(order.id)">取消订单</el-button>
                </template>
                <template v-else-if="order.status === 'pending_receive'">
                  <el-button type="primary" @click="handleConfirmOrder(order.id)">确认收货</el-button>
                </template>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="fetchOrders"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserOrders, payOrder, cancelOrder, confirmOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const orders = ref([])
const loading = ref(false)
const activeTab = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status) => {
  const statusMap = {
    'pending_pay': '待支付',
    'pending_deliver': '待发货',
    'pending_receive': '待收货',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunding': '退款中',
    'refunded': '已退款'
  }
  return statusMap[status] || status
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getUserOrders(userStore.userId, activeTab.value || undefined, currentPage.value - 1, pageSize.value)
    orders.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取订单失败')
    orders.value = getMockOrders()
    total.value = 2
  } finally {
    loading.value = false
  }
}

const getMockOrders = () => {
  return [
    {
      id: 1,
      orderNo: 'ORD202401010001',
      status: 'pending_pay',
      totalAmount: 299,
      items: [
        { id: 1, productName: '时尚连衣裙', price: 299, quantity: 1, productImage: 'https://picsum.photos/80/80?random=1' }
      ]
    },
    {
      id: 2,
      orderNo: 'ORD202401010002',
      status: 'completed',
      totalAmount: 598,
      items: [
        { id: 1, productName: '运动蓝牙耳机', price: 299, quantity: 2, productImage: 'https://picsum.photos/80/80?random=2' }
      ]
    }
  ]
}

const goToDetail = (orderId) => {
  router.push({ name: 'OrderDetail', params: { id: orderId } })
}

const handlePayOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确认付款？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await payOrder(orderId, userStore.userId)
    ElMessage.success('付款成功')
    fetchOrders()
  } catch {
    // 取消
  }
}

const handleCancelOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定取消订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(orderId, userStore.userId)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch {
    // 取消
  }
}

const handleConfirmOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确认收货？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await confirmOrder(orderId, userStore.userId)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch {
    // 取消
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.order-status {
  color: #409eff;
  font-weight: bold;
}

.order-items {
  padding: 16px;
  cursor: pointer;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.order-item:last-child {
  margin-bottom: 0;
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
  margin: 0 0 4px;
  font-size: 14px;
}

.item-info p {
  margin: 0;
  color: #999;
}

.item-price {
  color: #f56c6c;
  font-weight: bold;
}

.more-items {
  text-align: center;
  color: #999;
  padding-top: 8px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-top: 1px solid #ebeef5;
}

.order-total {
  font-size: 16px;
}

.order-total strong {
  font-size: 20px;
  color: #f56c6c;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
