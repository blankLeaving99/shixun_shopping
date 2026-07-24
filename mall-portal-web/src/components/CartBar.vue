<template>
  <van-submit-bar
    :price="totalPrice"
    :button-text="submitText"
    :disabled="!selectedCount"
    :loading="loading"
    :safe-area-inset-bottom="true"
    @submit="$emit('submit')"
  >
    <van-checkbox v-model="allSelected" @change="$emit('selectAll', $event)">
      全选
    </van-checkbox>
    <template #tip>
      <slot name="tip" />
    </template>
  </van-submit-bar>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  totalPrice: number
  selectedCount: number
  submitText?: string
  loading?: boolean
  allSelected?: boolean
}>(), {
  submitText: '结算',
  loading: false,
  allSelected: false
})

defineEmits<{
  (e: 'submit'): void
  (e: 'selectAll', val: boolean): void
}>()
</script>
