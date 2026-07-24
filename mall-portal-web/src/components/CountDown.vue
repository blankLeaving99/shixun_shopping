<template>
  <span class="countdown" :class="{ expired: isExpired }">
    <slot v-if="isExpired" name="expired">已结束</slot>
    <template v-else>
      <span v-if="showDays" class="countdown-item">
        <span class="num">{{ days }}</span><span class="label">天</span>
      </span>
      <span class="countdown-item">
        <span class="num">{{ pad(hours) }}</span><span class="label">时</span>
      </span>
      <span class="countdown-sep">:</span>
      <span class="countdown-item">
        <span class="num">{{ pad(minutes) }}</span><span class="label">分</span>
      </span>
      <span class="countdown-sep">:</span>
      <span class="countdown-item">
        <span class="num">{{ pad(seconds) }}</span><span class="label">秒</span>
      </span>
    </template>
  </span>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const props = withDefaults(defineProps<{
  time: number | string
  showDays?: boolean
}>(), {
  showDays: false
})

const remaining = ref(0)
let timer: ReturnType<typeof setInterval> | null = null

const isExpired = computed(() => remaining.value <= 0)

const days = computed(() => Math.floor(remaining.value / 86400))
const hours = computed(() => Math.floor((remaining.value % 86400) / 3600))
const minutes = computed(() => Math.floor((remaining.value % 3600) / 60))
const seconds = computed(() => remaining.value % 60)

const pad = (n: number) => String(n).padStart(2, '0')

const calcRemaining = () => {
  const target = new Date(props.time).getTime()
  const now = Date.now()
  remaining.value = Math.max(0, Math.floor((target - now) / 1000))
}

onMounted(() => {
  calcRemaining()
  timer = setInterval(calcRemaining, 1000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.countdown {
  display: inline-flex;
  align-items: center;
  gap: 2px;

  &.expired {
    color: #999;
  }

  .countdown-item {
    display: inline-flex;
    align-items: center;
    gap: 2px;

    .num {
      display: inline-block;
      min-width: 20px;
      text-align: center;
      background: #333;
      color: #fff;
      border-radius: 3px;
      padding: 1px 4px;
      font-size: 13px;
      font-weight: bold;
    }

    .label {
      font-size: 12px;
      color: #666;
    }
  }

  .countdown-sep {
    color: #333;
    font-weight: bold;
  }
}
</style>
