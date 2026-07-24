<template>
  <van-image-preview
    v-model:show="show"
    :images="images"
    :start-position="startPosition"
    :close-on-popstate="true"
    @change="onChange"
  />
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = withDefaults(defineProps<{
  images: string[]
  startPosition?: number
}>(), {
  startPosition: 0
})

const show = ref(false)
const currentIndex = ref(props.startPosition)

const emit = defineEmits<{
  (e: 'change', index: number): void
}>()

const open = (index?: number) => {
  currentIndex.value = index ?? 0
  show.value = true
}

const onChange = (index: number) => {
  currentIndex.value = index
  emit('change', index)
}

defineExpose({ open })
</script>
