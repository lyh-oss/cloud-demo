<template>
  <el-footer class="footer">
    <div class="footer-content">
      <div class="footer-section">
        <h3>关于我们</h3>
        <p>Cloud商城 - 您的购物首选平台</p>
      </div>
      <div class="footer-section">
        <h3>帮助中心</h3>
        <p>客服热线: 400-123-4567</p>
      </div>
      <div class="footer-section">
        <h3>友情链接</h3>
        <p>更多精彩，敬请期待</p>
      </div>
    </div>
    <div class="copyright">
      © 2024 Cloud商城 版权所有
    </div>
  </el-footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #f5f5f5;
  margin-top: 40px;
  padding: 40px 0 20px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-around;
}

.footer-section {
  text-align: center;
}

.footer-section h3 {
  margin-bottom: 16px;
  color: #333;
}

.footer-section p {
  color: #666;
  margin: 0;
}

.copyright {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ddd;
  color: #999;
}
</style>
