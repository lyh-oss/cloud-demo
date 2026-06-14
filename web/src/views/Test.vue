<template>
  <div class="test-page">
    <h1>测试页面</h1>
    <p>这是一个测试页面，用于验证Vue应用是否正常工作</p>
    <el-button type="primary" @click="showMessage">点击测试</el-button>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'

const showMessage = () => {
  ElMessage.success('Vue应用正常工作！')
}
</script>

<style scoped>
.test-page {
  padding: 40px;
  text-align: center;
}

.test-page h1 {
  color: #409eff;
  margin-bottom: 20px;
}
</style>