<template>
  <div class="home-page">
    <TopNavBar />
    <main class="main-content">
      <BannerCarousel />
      <TodayRecommend />
      <ProductGrid :products="guessLikeProducts" />
    </main>
    <FooterSection />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import TopNavBar from '@/components/TopNavBar.vue'
import BannerCarousel from '@/components/BannerCarousel.vue'
import TodayRecommend from '@/components/TodayRecommend.vue'
import ProductGrid from '@/components/ProductGrid.vue'
import FooterSection from '@/components/FooterSection.vue'
import { productApi } from '@/api'

const guessLikeProducts = ref([])

onMounted(async () => {
  try {
    const res = await productApi.getHomeData()
    guessLikeProducts.value = res.data?.guessLikeProducts || res.data?.hotProducts || []
  } catch (error) {
    console.error('获取推荐商品失败:', error)
    guessLikeProducts.value = []
  }
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: linear-gradient(180deg, var(--bg-color) 0%, #fff 100%);
}

.main-content {
  background: transparent;
  padding: 0 0 40px 0;
}
</style>