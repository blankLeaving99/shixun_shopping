<template>
  <div class="empty-state">
    <van-icon :name="icon" :size="80" :color="color" />
    <p class="empty-text">{{ text }}</p>
    <van-button v-if="btnText" :type="btnType" size="small" @click="$emit('action')">
      {{ btnText }}
    </van-button>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  text?: string
  icon?: string
  color?: string
  btnText?: string
  btnType?: 'primary' | 'default' | 'success' | 'warning' | 'danger'
}>(), {
  text: '暂无数据',
  icon: 'info-o',
  color: '#dcdee0',
  btnType: 'primary'
})

defineEmits<{
  (e: 'action'): void
}>()
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;

  .empty-text {
    margin: 12px 0;
    font-size: 14px;
    color: #969799;
  }
}
</style>
