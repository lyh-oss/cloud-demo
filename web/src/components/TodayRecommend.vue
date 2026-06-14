<template>
  <section class="today-recommend">
    <div class="section-header">
      <h2 class="section-title">
        <span class="title-icon">🔥</span>
        今日推荐
      </h2>
    </div>
    <div class="recommend-container">
      <button class="scroll-btn left" @click="scrollLeft" :disabled="!canScrollLeft">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="15,18 9,12 15,6"></polyline>
        </svg>
      </button>
      <div class="recommend-scroll" ref="scrollRef">
        <div class="recommend-list">
          <ProductCard
            v-for="(product, index) in products"
            :key="product.id"
            :product="product"
            class="recommend-item"
            :style="{ animationDelay: `${index * 50}ms` }"
          />
        </div>
      </div>
      <button class="scroll-btn right" @click="scrollRight" :disabled="!canScrollRight">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="9,18 15,12 9,6"></polyline>
        </svg>
      </button>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import ProductCard from './ProductCard.vue'
import { productApi } from '@/api'

const products = ref([])
const scrollRef = ref(null)
const canScrollLeft = ref(false)
const canScrollRight = ref(true)

const updateScrollButtons = () => {
  if (scrollRef.value) {
    const { scrollLeft, scrollWidth, clientWidth } = scrollRef.value
    canScrollLeft.value = scrollLeft > 0
    canScrollRight.value = scrollLeft < scrollWidth - clientWidth - 10
  }
}

const scrollLeft = () => {
  if (scrollRef.value) {
    scrollRef.value.scrollBy({ left: -240, behavior: 'smooth' })
  }
}

const scrollRight = () => {
  if (scrollRef.value) {
    scrollRef.value.scrollBy({ left: 240, behavior: 'smooth' })
  }
}

onMounted(async () => {
  const res = await productApi.getHomeData()
  products.value = res.data?.recommendProducts || []

  if (scrollRef.value) {
    scrollRef.value.addEventListener('scroll', updateScrollButtons)
    updateScrollButtons()
  }
})
</script>

<style scoped>
.today-recommend {
  width: 1200px;
  margin: 32px auto;
  padding: 0 24px;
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

.recommend-container {
  position: relative;
  background: var(--bg-light);
  border-radius: var(--radius-large);
  padding: 16px 0;
  box-shadow: var(--shadow-light);
}

.recommend-scroll {
  overflow-x: auto;
  scroll-behavior: smooth;
  scrollbar-width: none;
  -ms-overflow-style: none;
  padding: 0 20px;
}

.recommend-scroll::-webkit-scrollbar {
  display: none;
}

.recommend-list {
  display: flex;
  gap: 20px;
  padding: 10px 0;
}

.recommend-item {
  flex-shrink: 0;
  width: 230px;
  animation: slideUp 0.5s ease forwards;
  opacity: 0;
}

.scroll-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  z-index: 5;
  box-shadow: var(--shadow-medium);
}

.scroll-btn svg {
  width: 22px;
  height: 22px;
  color: var(--primary-color);
  transition: color var(--transition-fast);
}

.scroll-btn:hover:not(:disabled) {
  background: var(--primary-gradient);
  transform: translateY(-50%) scale(1.1);
}

.scroll-btn:hover:not(:disabled) svg {
  color: #fff;
}

.scroll-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.scroll-btn.left {
  left: -22px;
}

.scroll-btn.right {
  right: -22px;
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
