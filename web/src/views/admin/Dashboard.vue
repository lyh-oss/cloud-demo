<template>
  <div class="dashboard">
    <div class="page-title">
      <h2>数据概览</h2>
    </div>
    
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon blue">👥</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalUsers }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon green">📦</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalProducts }}</div>
          <div class="stat-label">总商品数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon orange">🛒</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalOrders }}</div>
          <div class="stat-label">总订单数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon red">💰</div>
        <div class="stat-info">
          <div class="stat-value">¥{{ stats.totalSales.toFixed(2) }}</div>
          <div class="stat-label">总销售额</div>
        </div>
      </div>
    </div>
    
    <div class="content-grid">
      <div class="panel">
        <h3>今日数据</h3>
        <div class="today-stats">
          <div class="today-item">
            <span>今日订单</span>
            <strong>{{ stats.todayOrders }}</strong>
          </div>
          <div class="today-item">
            <span>今日销售额</span>
            <strong>¥{{ stats.todaySales.toFixed(2) }}</strong>
          </div>
          <div class="today-item">
            <span>新增用户</span>
            <strong>{{ stats.todayNewUsers }}</strong>
          </div>
        </div>
      </div>
      
      <div class="panel">
        <h3>待处理事项</h3>
        <div class="pending-stats">
          <div class="pending-item">
            <span>待处理订单</span>
            <strong class="warning">{{ stats.pendingOrders }}</strong>
          </div>
          <div class="pending-item">
            <span>低库存商品</span>
            <strong class="danger">{{ stats.lowStockProducts }}</strong>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const stats = reactive({
  totalUsers: 0,
  totalProducts: 0,
  totalOrders: 0,
  totalSales: 0,
  todayOrders: 0,
  todaySales: 0,
  todayNewUsers: 0,
  pendingOrders: 0,
  lowStockProducts: 0
})

onMounted(async () => {
  try {
    const response = await adminApi.getDashboard()
    if (response.code === 200 && response.data) {
      Object.assign(stats, response.data)
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  }
})
</script>

<style scoped>
.page-title h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-icon.blue { background: #e6f7ff; }
.stat-icon.green { background: #f6ffed; }
.stat-icon.orange { background: #fff7e6; }
.stat-icon.red { background: #fff1f0; }

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  color: #999;
  font-size: 14px;
  margin-top: 4px;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.panel {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.panel h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
}

.today-stats,
.pending-stats {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.today-item,
.pending-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 6px;
}

.today-item span,
.pending-item span {
  color: #666;
}

.today-item strong,
.pending-item strong {
  font-size: 20px;
  color: #333;
}

.warning {
  color: #e6a23c !important;
}

.danger {
  color: #f56c6c !important;
}
</style>
