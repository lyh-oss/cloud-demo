<template>
  <div class="category-sidebar" @mouseleave="closeAll">
    <ul class="category-list">
      <li
        v-for="category in categories"
        :key="category.id"
        class="category-item"
        @mouseenter="activeCategory = category.id"
        @mouseleave="activeCategory = null"
        @click="handleCategoryClick(category)"
      >
        <span class="category-icon">{{ category.icon }}</span>
        <span class="category-name">{{ category.name }}</span>
        <span class="arrow">›</span>

        <!-- 子分类面板 -->
        <transition name="slide">
          <div v-if="activeCategory === category.id && category.children?.length" class="sub-category-panel" @click.stop>
            <div class="sub-category-content">
              <router-link
                v-for="child in category.children"
                :key="child.id"
                :to="`/category/${child.id}`"
                class="sub-category-item"
              >
                {{ child.name }}
              </router-link>
            </div>
          </div>
        </transition>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

defineProps({
  categories: {
    type: Array,
    default: () => []
  }
})

const router = useRouter()
const activeCategory = ref(null)

const closeAll = () => {
  activeCategory.value = null
}

const handleCategoryClick = (category) => {
  if (!category.children || category.children.length === 0) {
    router.push(`/category/${category.id}`)
  }
}
</script>

<style scoped>
.category-sidebar {
  position: absolute;
  left: 0;
  top: 0;
  width: 200px;
  height: 100%;
  background: linear-gradient(180deg, rgba(26, 26, 46, 0.98) 0%, rgba(22, 33, 62, 0.98) 100%);
  z-index: 10;
  backdrop-filter: blur(10px);
}

.category-list {
  padding: 12px 0;
}

.category-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: #fff;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
  font-size: 14px;
  font-weight: 500;
}

.category-item:hover,
.category-item.active {
  background: var(--primary-gradient);
}

.category-icon {
  font-size: 20px;
  margin-right: 12px;
}

.category-name {
  flex: 1;
}

.arrow {
  font-size: 18px;
  opacity: 0.7;
  transition: transform var(--transition-fast);
}

.category-item:hover .arrow {
  transform: translateX(4px);
}

.sub-category-panel {
  position: absolute;
  left: 100%;
  top: 0;
  min-width: 240px;
  background: #fff;
  border-radius: 0 var(--radius-large) var(--radius-large) 0;
  box-shadow: var(--shadow-heavy);
  z-index: 100;
  overflow: hidden;
}

.sub-category-content {
  padding: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.sub-category-item {
  padding: 8px 20px;
  background: var(--bg-color);
  color: var(--text-primary);
  border-radius: var(--radius-round);
  font-size: 14px;
  font-weight: 500;
  transition: all var(--transition-fast);
  white-space: nowrap;
  border: 1px solid var(--border-color);
}

.sub-category-item:hover {
  background: var(--primary-gradient);
  color: #fff;
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

/* 滑入动画 */
.slide-enter-active,
.slide-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>
