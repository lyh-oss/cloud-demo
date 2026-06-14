<template>
  <div class="placeholder-image" :style="placeholderStyle">
    <span v-if="text" class="placeholder-text">{{ text }}</span>
    <span v-else class="placeholder-icon">🖼️</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  width: {
    type: [Number, String],
    default: 200
  },
  height: {
    type: [Number, String],
    default: 200
  },
  text: {
    type: String,
    default: ''
  },
  color: {
    type: String,
    default: '#409EFF'
  }
})

const placeholderStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height,
  backgroundColor: props.color,
  opacity: 0.8
}))
</script>

<style scoped>
.placeholder-image {
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  background: linear-gradient(135deg, var(--color, #409EFF) 0%, rgba(255,255,255,0.3) 100%);
}

.placeholder-text {
  color: white;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  padding: 8px;
  word-break: break-word;
}

.placeholder-icon {
  font-size: 32px;
  opacity: 0.5;
}
</style>
