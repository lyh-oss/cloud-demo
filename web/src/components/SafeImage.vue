<template>
  <img 
    v-if="!error && src" 
    :src="src" 
    :alt="alt"
    :style="imgStyle"
    @error="handleError"
    @load="handleLoad"
  />
  <PlaceholderImage 
    v-else
    :width="width"
    :height="height"
    :text="placeholderText"
    :color="placeholderColor"
  />
</template>

<script setup>
import { ref, computed } from 'vue'
import PlaceholderImage from './PlaceholderImage.vue'

const props = defineProps({
  src: {
    type: String,
    default: ''
  },
  alt: {
    type: String,
    default: ''
  },
  width: {
    type: [Number, String],
    default: 200
  },
  height: {
    type: [Number, String],
    default: 200
  },
  placeholderText: {
    type: String,
    default: ''
  },
  placeholderColor: {
    type: String,
    default: '#409EFF'
  }
})

const error = ref(false)

const imgStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height,
  objectFit: 'cover'
}))

const handleError = () => {
  error.value = true
}

const handleLoad = () => {
  error.value = false
}
</script>

<style scoped>
img {
  display: block;
}
</style>
