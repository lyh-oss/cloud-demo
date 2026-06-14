<template>
  <footer class="footer-section">
    <!-- 服务保障 -->
    <div class="service-promises">
      <div class="promise-content">
        <div class="promise-item">
          <div class="promise-icon">🚚</div>
          <div class="promise-text">
            <h4>物流保障</h4>
            <p>全场包邮急速发货</p>
          </div>
        </div>
        <div class="promise-item">
          <div class="promise-icon">💰</div>
          <div class="promise-text">
            <h4>退款无忧</h4>
            <p>7天无理由退换货</p>
          </div>
        </div>
        <div class="promise-item">
          <div class="promise-icon">🛡️</div>
          <div class="promise-text">
            <h4>正品保证</h4>
            <p>假一罚十放心购</p>
          </div>
        </div>
        <div class="promise-item">
          <div class="promise-icon">📞</div>
          <div class="promise-text">
            <h4>专属客服</h4>
            <p>7x24小时贴心服务</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部链接 -->
    <div class="footer-links">
      <div class="links-content">
        <div class="links-section">
          <h5>新手入门</h5>
          <a href="#">购物指南</a>
          <a href="#">配送方式</a>
          <a href="#">支付方式</a>
        </div>
        <div class="links-section">
          <h5>售后服务</h5>
          <a href="#">退换货政策</a>
          <a href="#">退款说明</a>
          <a href="#">维修保养</a>
        </div>
        <div class="links-section">
          <h5>关于云商城</h5>
          <a href="#">关于我们</a>
          <a href="#">联系我们</a>
          <a href="#">加入我们</a>
        </div>
        <div class="links-section">
          <h5>关注我们</h5>
          <a href="#">新浪微博</a>
          <a href="#">官方微信</a>
          <a href="#">手机APP</a>
        </div>
        <div class="qr-code-section">
          <h5>扫码下载APP</h5>
          <div class="qr-code"></div>
        </div>
      </div>
    </div>

    <!-- 版权信息 -->
    <div class="footer-bottom">
      <div class="bottom-content">
        <p>© 2024 云商城 All Rights Reserved | 增值电信业务经营许可证：xxx-xxxx号 | 公安局备案号：xxxxxxx</p>
        <p>本站推荐使用 Chrome、Firefox、Safari、IE9+ 等浏览器访问</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer-section {
  background: linear-gradient(180deg, var(--secondary-color) 0%, #16213e 100%);
  color: #fff;
  margin-top: 60px;
}

.service-promises {
  background: linear-gradient(90deg, #252542 0%, #2d2d52 50%, #252542 100%);
}

.promise-content {
  display: flex;
  justify-content: space-around;
  width: 1200px;
  margin: 0 auto;
  padding: 40px 0;
}

.promise-item {
  display: flex;
  align-items: center;
  gap: 20px;
  transition: transform var(--transition-fast);
}

.promise-item:hover {
  transform: translateY(-4px);
}

.promise-icon {
  font-size: 44px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
}

.promise-text h4 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 6px;
  color: #fff;
}

.promise-text p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.footer-links {
  padding: 50px 0;
}

.links-content {
  display: flex;
  justify-content: space-between;
  width: 1200px;
  margin: 0 auto;
}

.links-section h5 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 20px;
  color: #fff;
}

.links-section a {
  display: block;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 12px;
  transition: all var(--transition-fast);
  position: relative;
}

.links-section a:hover {
  color: var(--primary-color);
  transform: translateX(4px);
}

.qr-code-section {
  text-align: center;
}

.qr-code-section h5 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 20px;
  color: #fff;
}

.qr-code {
  width: 140px;
  height: 140px;
  background: #fff;
  border-radius: var(--radius-large);
  margin: 0 auto;
  box-shadow: var(--shadow-heavy);
  transition: transform var(--transition-fast);
}

.qr-code:hover {
  transform: scale(1.05);
}

.footer-bottom {
  background: #0f0f1a;
  padding: 24px 0;
}

.bottom-content {
  width: 1200px;
  margin: 0 auto;
  text-align: center;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.bottom-content p {
  margin-bottom: 10px;
}

.bottom-content p:last-child {
  margin-bottom: 0;
}
</style>
