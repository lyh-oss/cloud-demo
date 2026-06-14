<template>
  <div class="products-page">
    <div class="page-header">
      <h2>商品管理</h2>
      <button @click="addProduct" class="add-btn">添加商品</button>
    </div>
    
    <div class="search-bar">
      <input 
        v-model="searchKeyword" 
        placeholder="搜索商品名称" 
        @keyup.enter="loadProducts"
      />
      <button @click="loadProducts">搜索</button>
    </div>
    
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商品名称</th>
            <th>价格</th>
            <th>库存</th>
            <th>销量</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="product in products" :key="product.id">
            <td>{{ product.id }}</td>
            <td>{{ product.name }}</td>
            <td>¥{{ product.price }}</td>
            <td>{{ product.stock }}</td>
            <td>{{ product.salesCount || 0 }}</td>
            <td>
              <span :class="['status', product.status === 1 ? 'active' : 'inactive']">
                {{ product.status === 1 ? '上架' : '下架' }}
              </span>
            </td>
            <td>
              <button @click="editProduct(product)" class="edit-btn">编辑</button>
              <button @click="toggleStatus(product)" class="status-btn">{{ product.status === 1 ? '下架' : '上架' }}</button>
              <button @click="deleteProduct(product.id)" class="delete-btn">删除</button>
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

    <div v-if="showDialog" class="modal-overlay" @click.self="closeDialog">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑商品' : '添加商品' }}</h3>
          <button @click="closeDialog" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveProduct">
            <div class="form-group">
              <label>商品名称</label>
              <input v-model="formData.name" required />
            </div>
            <div class="form-group">
              <label>价格</label>
              <input v-model.number="formData.price" type="number" step="0.01" required />
            </div>
            <div class="form-group">
              <label>库存</label>
              <input v-model.number="formData.stock" type="number" required />
            </div>
            <div class="form-group">
              <label>分类ID</label>
              <input v-model.number="formData.categoryId" type="number" />
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea v-model="formData.description"></textarea>
            </div>
            <div class="form-group">
              <label>商品主图</label>
              <div class="upload-area">
                <div v-if="formData.mainImage" class="image-preview">
                  <img :src="formData.mainImage" alt="商品图片" />
                  <button type="button" @click="clearImage" class="clear-btn">×</button>
                </div>
                <div v-else class="upload-placeholder">
                  <input 
                    type="file" 
                    ref="fileInput"
                    accept="image/*"
                    @change="handleFileUpload"
                    style="display: none"
                  />
                  <button type="button" @click="$refs.fileInput?.click()" class="upload-btn">
                    点击上传图片
                  </button>
                  <p class="upload-tip">支持 JPG、PNG、GIF 格式，建议尺寸 800x800</p>
                </div>
              </div>
              <div class="url-input">
                <label>或输入图片URL</label>
                <input v-model="formData.mainImage" placeholder="https://..." />
              </div>
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model.number="formData.status">
                <option :value="1">上架</option>
                <option :value="0">下架</option>
              </select>
            </div>
            <div class="form-actions">
              <button type="button" @click="closeDialog" class="cancel-btn">取消</button>
              <button type="submit" class="submit-btn">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { adminApi } from '@/api/admin'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const products = ref([])
const searchKeyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)
const showDialog = ref(false)
const isEdit = ref(false)

const formData = reactive({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  categoryId: null,
  description: '',
  mainImage: '',
  status: 1
})

const loadProducts = async () => {
  try {
    const response = await adminApi.getProducts({ 
      page: page.value, 
      size: pageSize.value,
      keyword: searchKeyword.value 
    })
    
    if (response.code === 200) {
      products.value = response.data?.content || response.data || []
      totalPages.value = response.data?.totalPages || 1
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品失败')
  }
}

const editProduct = (product) => {
  isEdit.value = true
  formData.id = product.id
  formData.name = product.name
  formData.price = parseFloat(product.price) || 0
  formData.stock = product.stock
  formData.categoryId = product.categoryId
  formData.description = product.description || ''
  formData.mainImage = product.mainImage || ''
  formData.status = product.status
  showDialog.value = true
}

const addProduct = () => {
  isEdit.value = false
  formData.id = null
  formData.name = ''
  formData.price = 0
  formData.stock = 0
  formData.categoryId = null
  formData.description = ''
  formData.mainImage = ''
  formData.status = 1
  showDialog.value = true
}

const closeDialog = () => {
  showDialog.value = false
}

const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return
  }
  
  const formDataUpload = new FormData()
  formDataUpload.append('file', file)
  
  try {
    const response = await axios.post('/api/upload/image', formDataUpload, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    
    if (response.data.code === 200) {
      formData.mainImage = response.data.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(response.data.message || '上传失败')
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败，请稍后重试')
  }
  
  event.target.value = ''
}

const clearImage = () => {
  formData.mainImage = ''
}

const saveProduct = async () => {
  try {
    let response
    if (isEdit.value) {
      response = await adminApi.updateProduct(formData.id, formData)
    } else {
      response = await adminApi.createProduct(formData)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEdit.value ? '编辑成功' : '添加成功')
      closeDialog()
      loadProducts()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const toggleStatus = async (product) => {
  const newStatus = product.status === 1 ? 0 : 1
  try {
    const response = await adminApi.updateProductStatus(product.id, newStatus)
    if (response.code === 200) {
      ElMessage.success(newStatus === 1 ? '商品已上架' : '商品已下架')
      product.status = newStatus
    }
  } catch (error) {
    console.error('状态切换失败:', error)
    ElMessage.error('状态切换失败')
  }
}

const deleteProduct = async (id) => {
  if (!confirm('确定要删除这个商品吗？')) return
  
  try {
    const response = await adminApi.deleteProduct(id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadProducts()
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadProducts()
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

.add-btn {
  padding: 10px 20px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.add-btn:hover {
  background: #66b1ff;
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

.status.active {
  background: #e6f7ff;
  color: #1890ff;
}

.status.inactive {
  background: #f5f5f5;
  color: #999;
}

.edit-btn,
.delete-btn,
.status-btn {
  padding: 4px 8px;
  margin-right: 6px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.edit-btn {
  background: #e6f7ff;
  color: #1890ff;
}

.status-btn {
  background: #f6ffed;
  color: #52c41a;
}

.delete-btn {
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

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: #fff;
  border-radius: 8px;
  width: 480px;
  max-width: 90%;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 80px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 24px;
}

.cancel-btn {
  padding: 8px 20px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.submit-btn {
  padding: 8px 20px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.submit-btn:hover {
  background: #66b1ff;
}

.upload-area {
  margin-bottom: 12px;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 200px;
  border: 1px dashed #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.clear-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  border: none;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-placeholder {
  width: 200px;
  height: 200px;
  border: 2px dashed #ddd;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-placeholder:hover {
  border-color: #409eff;
}

.upload-btn {
  padding: 8px 16px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.upload-btn:hover {
  background: #66b1ff;
}

.upload-tip {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.url-input {
  margin-top: 12px;
}

.url-input label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}
</style>