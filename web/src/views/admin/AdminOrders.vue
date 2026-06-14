<template>
  <div class="orders-page">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>
    
    <div class="search-bar">
      <input 
        v-model="searchKeyword" 
        placeholder="搜索订单号或用户名" 
        @keyup.enter="loadOrders"
      />
      <select v-model="statusFilter">
        <option value="">全部状态</option>
        <option value="pending_pay">待支付</option>
        <option value="pending_deliver">待发货</option>
        <option value="pending_receive">待收货</option>
        <option value="completed">已完成</option>
        <option value="cancelled">已取消</option>
      </select>
      <button @click="loadOrders">搜索</button>
    </div>
    
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户名</th>
            <th>商品数量</th>
            <th>总金额</th>
            <th>订单状态</th>
            <th>下单时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.orderNo }}</td>
            <td>{{ order.userId }}</td>
            <td>{{ order.items ? order.items.length : 0 }}</td>
            <td>¥{{ order.totalAmount }}</td>
            <td>
              <span :class="['status', 'status-' + (order.status || '').replace(/_/g, '-')]">
                {{ getStatusText(order.status) }}
              </span>
            </td>
            <td>{{ formatTime(order.createdAt) }}</td>
            <td>
              <button @click="viewOrder(order)" class="view-btn">查看</button>
              <button 
                v-if="order.status === 'pending_deliver'" 
                @click="shipOrder(order)" 
                class="ship-btn"
              >
                发货
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <div class="pagination">
      <button @click="page--" :disabled="page <= 1">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页</span>
      <button @click="page++" :disabled="page >= totalPages">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const orders = ref([])
const searchKeyword = ref('')
const statusFilter = ref('')
const page = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)

const getStatusText = (status) => {
  const map = {
    'pending_pay': '待支付',
    'pending_deliver': '待发货',
    'pending_receive': '待收货',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunding': '退款中',
    'refunded': '已退款'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const loadOrders = async () => {
  try {
    const response = await adminApi.getOrders({ 
      page: page.value - 1, 
      size: pageSize.value,
      keyword: searchKeyword.value,
      status: statusFilter.value
    })
    
    if (response.code === 200) {
      orders.value = response.data?.content || response.data || []
      totalPages.value = response.data?.totalPages || 1
    }
  } catch (error) {
    console.error('加载订单失败:', error)
    ElMessage.error('加载订单失败')
  }
}

const viewOrder = (order) => {
  ElMessage.info('查看订单功能开发中')
}

const shipOrder = async (order) => {
  const deliveryCompany = prompt('请输入快递公司名称（如：顺丰速运、圆通速递）：')
  if (!deliveryCompany) return
  
  const deliveryNo = prompt('请输入快递单号：')
  if (!deliveryNo) return
  
  try {
    const response = await adminApi.deliverOrder(order.id, { deliveryCompany, deliveryNo })
    if (response.code === 200) {
      ElMessage.success('发货成功')
      loadOrders()
    }
  } catch (error) {
    console.error('发货失败:', error)
    ElMessage.error('发货失败')
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 24px;
  color: #333;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-bar input {
  flex: 1;
  height: 40px;
  padding: 0 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.search-bar select {
  height: 40px;
  padding: 0 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.search-bar button {
  padding: 0 20px;
  height: 40px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.table-container {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f9f9f9;
  font-weight: 600;
  color: #333;
}

.data-table tbody tr:hover {
  background: #f9f9f9;
}

.status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.status-pending-pay { background: #fff7e6; color: #faad14; }
.status-pending-deliver { background: #e6f7ff; color: #1890ff; }
.status-pending-receive { background: #f6ffed; color: #52c41a; }
.status-completed { background: #f9f9f9; color: #999; }
.status-cancelled { background: #fff1f0; color: #f56c6c; }
.status-refunding { background: #fff7e6; color: #faad14; }

.view-btn,
.ship-btn {
  padding: 4px 12px;
  margin-right: 8px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.view-btn {
  background: #e6f7ff;
  color: #1890ff;
}

.ship-btn {
  background: #f6ffed;
  color: #52c41a;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
}

.pagination button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:hover:not(:disabled) {
  border-color: #409eff;
  color: #409eff;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
