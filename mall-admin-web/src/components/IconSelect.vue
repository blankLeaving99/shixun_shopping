<template>
  <el-popover placement="bottom" width="300" trigger="click">
    <template #reference>
      <el-input
        :model-value="modelValue"
        placeholder="选择图标"
        readonly
        :prefix-icon="modelValue ? dynamicIcon : undefined"
      >
        <template #append>
          <el-button @click="visible = !visible">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </template>
    <div class="icon-picker">
      <el-input v-model="search" placeholder="搜索图标" size="small" clearable />
      <div class="icon-list">
        <div
          v-for="icon in filteredIcons"
          :key="icon"
          class="icon-item"
          :class="{ active: modelValue === icon }"
          @click="selectIcon(icon)"
        >
          <el-icon :size="20"><component :is="icon" /></el-icon>
          <span>{{ icon }}</span>
        </div>
      </div>
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import * as Icons from '@element-plus/icons-vue'

const props = defineProps<{
  modelValue?: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
}>()

const search = ref('')
const visible = ref(false)

const icons = Object.keys(Icons).filter(k => k !== 'default')

const filteredIcons = computed(() => {
  if (!search.value) return icons
  return icons.filter(k => k.toLowerCase().includes(search.value.toLowerCase()))
})

const dynamicIcon = computed(() => {
  return props.modelValue ? (Icons as any)[props.modelValue] : undefined
})

const selectIcon = (icon: string) => {
  emit('update:modelValue', icon)
  visible.value = false
}
</script>

<style lang="scss" scoped>
.icon-picker {
  max-height: 300px;
  overflow-y: auto;

  .icon-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 8px;

    .icon-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      width: 60px;
      padding: 6px;
      border-radius: 4px;
      cursor: pointer;
      font-size: 12px;

      &:hover, &.active {
        background: #ecf5ff;
        color: #409eff;
      }
    }
  }
}
</style>
