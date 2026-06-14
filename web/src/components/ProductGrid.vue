<template>
  <section class="product-grid">
    <div class="section-header">
      <h2 class="section-title">
        <span class="title-icon">💝</span>
        猜你喜欢
      </h2>
    </div>
    <div class="product-list">
      <ProductCard
        v-for="(product, index) in products"
        :key="product.id"
        :product="product"
        class="grid-item"
        :style="{ animationDelay: `${index * 50}ms` }"
      />
    </div>
    <div class="load-more" v-if="hasMore">
      <button class="load-more-btn" @click="$emit('loadMore')" :disabled="loading">
        {{ loading ? '加载中...' : '加载更多' }}
      </button>
    </div>
  </section>
</template>

<script setup>
import ProductCard from './ProductCard.vue'

defineProps({
  products: {
    type: Array,
    default: () => []
  },
  hasMore: {
    type: Boolean,
    default: false
  },
  loading: {
    type: Boolean,
    default: false
  }
})

defineEmits(['loadMore'])
</script>

<style scoped>
.product-grid {
  width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
  background: var(--bg-light);
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-light);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 26px;
  font-weight: 800;
  color: var(--text-primary);
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 60px;
  height: 4px;
  background: var(--primary-gradient);
  border-radius: 2px;
}

.title-icon {
  font-size: 32px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 24px;
}

.grid-item {
  animation: slideUp 0.5s ease forwards;
  opacity: 0;
}

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.load-more-btn {
  padding: 14px 80px;
  background: var(--bg-light);
  border: 2px solid var(--primary-color);
  border-radius: var(--radius-round);
  font-size: 16px;
  font-weight: 600;
  color: var(--primary-color);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.load-more-btn:hover:not(:disabled) {
  background: var(--primary-gradient);
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.4);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
