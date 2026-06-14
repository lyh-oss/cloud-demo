<template>
  <div class="evaluations-page">
    <div class="page-header">
      <h2>评价管理</h2>
    </div>
    
    <div class="search-bar">
      <input 
        v-model="searchKeyword" 
        placeholder="搜索评价内容" 
        @keyup.enter="loadEvaluations"
      />
      <select v-model="ratingFilter">
        <option value="">全部评分</option>
        <option value="5">5星</option>
        <option value="4">4星</option>
        <option value="3">3星</option>
        <option value="2">2星</option>
        <option value="1">1星</option>
      </select>
      <button @click="loadEvaluations">搜索</button>
    </div>
    
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商品</th>
            <th>用户</th>
            <th>评分</th>
            <th>评价内容</th>
            <th>评价时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="evaluation in evaluations" :key="evaluation.id">
            <td>{{ evaluation.id }}</td>
            <td>{{ evaluation.productName }}</td>
            <td>{{ evaluation.username }}</td>
            <td>
              <span class="rating">{{ '★'.repeat(evaluation.rating) }}{{ '☆'.repeat(5 - evaluation.rating) }}</span>
            </td>
            <td>{{ evaluation.content }}</td>
            <td>{{ formatTime(evaluation.createdAt || evaluation.createTime) }}</td>
            <td>
              <button @click="deleteEvaluation(evaluation.id)" class="delete-btn">删除</button>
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

const evaluations = ref([])
const searchKeyword = ref('')
const ratingFilter = ref('')
const page = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const loadEvaluations = async () => {
  try {
    const response = await adminApi.getEvaluations({ 
      page: page.value - 1, 
      size: pageSize.value,
      keyword: searchKeyword.value,
      rating: ratingFilter.value
    })
    
    if (response.code === 200) {
      evaluations.value = response.data?.content || response.data || []
      totalPages.value = response.data?.totalPages || 1
    }
  } catch (error) {
    console.error('加载评价失败:', error)
    ElMessage.error('加载评价失败')
  }
}

const deleteEvaluation = async (id) => {
  if (!confirm('确定要删除这个评价吗？')) return
  
  try {
    const response = await adminApi.deleteEvaluation(id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadEvaluations()
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadEvaluations()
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

.rating {
  color: #faad14;
  font-size: 16px;
}

.delete-btn {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  background: #fff1f0;
  color: #f56c6c;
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
