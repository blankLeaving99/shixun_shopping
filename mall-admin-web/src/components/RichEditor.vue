<template>
  <div class="rich-editor">
    <textarea ref="editorRef" v-model="contentValue" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'

const props = withDefaults(defineProps<{
  modelValue: string
  height?: string
}>(), {
  height: '400px'
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
}>()

const editorRef = ref<HTMLTextAreaElement | null>(null)
const contentValue = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  contentValue.value = val
})

watch(contentValue, (val) => {
  emit('update:modelValue', val)
})
</script>

<style lang="scss" scoped>
.rich-editor {
  width: 100%;
}
</style>
