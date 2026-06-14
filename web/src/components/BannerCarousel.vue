<template>
  <div class="banner-carousel" @mouseenter="stopAutoPlay" @mouseleave="startAutoPlay">
    <div class="carousel-container">
      <transition name="fade" mode="out-in">
        <div
          class="carousel-slide"
          :key="currentIndex"
          :style="{ backgroundImage: `url(${banners[currentIndex]?.image})` }"
        >
          <a :href="banners[currentIndex]?.link" class="slide-link"></a>
        </div>
      </transition>

      <!-- 指示器 -->
      <div class="carousel-indicators">
        <span
          v-for="(banner, index) in banners"
          :key="banner.id"
          :class="['indicator', { active: index === currentIndex }]"
          @click="goToSlide(index)"
        ></span>
      </div>

      <!-- 左右箭头 -->
      <button class="carousel-arrow arrow-left" @click="prevSlide">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="15,18 9,12 15,6"></polyline>
        </svg>
      </button>
      <button class="carousel-arrow arrow-right" @click="nextSlide">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="9,18 15,12 9,6"></polyline>
        </svg>
      </button>
    </div>

    <!-- 左侧分类导航 -->
    <CategorySidebar :categories="categories" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import CategorySidebar from './CategorySidebar.vue'
import { bannerApi, categoryApi } from '@/api'
import { mockBanners, mockCategories } from '@/api/mock'

const banners = ref([])
const categories = ref([])
const currentIndex = ref(0)
let timer = null

const goToSlide = (index) => {
  currentIndex.value = index
}

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % banners.value.length
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + banners.value.length) % banners.value.length
}

const startAutoPlay = () => {
  timer = setInterval(nextSlide, 4000)
}

const stopAutoPlay = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

onMounted(async () => {
  try {
    const [bannerRes, categoryRes] = await Promise.all([bannerApi.getBanners(), categoryApi.getAllCategories()])
    banners.value = bannerRes.data || mockBanners
    categories.value = categoryRes.data || mockCategories
  } catch (error) {
    console.log('Banner/Category API failed, using mock data')
    banners.value = mockBanners
    categories.value = mockCategories
  }
  startAutoPlay()
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.banner-carousel {
  position: relative;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  height: 480px;
  border-radius: var(--radius-large);
  overflow: hidden;
  box-shadow: var(--shadow-heavy);
}

.carousel-container {
  position: relative;
  margin-left: 200px;
  height: 100%;
  overflow: hidden;
}

.carousel-slide {
  width: 100%;
  height: 100%;
  background-size: contain;
  background-position: center;
  background-repeat: no-repeat;
  background-color: #f5f5f5;
  transition: opacity 0.5s ease;
}

.slide-link {
  display: block;
  width: 100%;
  height: 100%;
}

.carousel-indicators {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 12px;
  background: rgba(0, 0, 0, 0.3);
  padding: 8px 16px;
  border-radius: var(--radius-round);
  backdrop-filter: blur(10px);
}

.indicator {
  width: 10px;
  height: 10px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.indicator.active {
  background: #fff;
  transform: scale(1.3);
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.8);
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.9);
}

.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48px;
  height: 72px;
  background: rgba(0, 0, 0, 0.4);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all var(--transition-normal);
  cursor: pointer;
  backdrop-filter: blur(5px);
}

.carousel-arrow svg {
  width: 28px;
  height: 28px;
}

.banner-carousel:hover .carousel-arrow {
  opacity: 1;
}

.arrow-left {
  left: 0;
  border-radius: 0 var(--radius-medium) var(--radius-medium) 0;
}

.arrow-right {
  right: 0;
  border-radius: var(--radius-medium) 0 0 var(--radius-medium);
}

.carousel-arrow:hover {
  background: rgba(255, 107, 53, 0.8);
}

/* 淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
