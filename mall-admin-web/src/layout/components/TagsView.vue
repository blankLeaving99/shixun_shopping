<template>
  <div class="tags-view">
    <el-tag
      v-for="tag in visitedViews"
      :key="tag.path"
      :type="tag.path === route.path ? 'primary' : 'info'"
      :closable="tag.path !== '/dashboard'"
      size="small"
      @click="router.push(tag.path)"
      @close="closeTag(tag)"
    >
      {{ tag.meta?.title || tag.path }}
    </el-tag>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTagsViewStore } from '@/stores/tagsView'

const route = useRoute()
const router = useRouter()
const tagsViewStore = useTagsViewStore()

const visitedViews = computed(() => tagsViewStore.visitedViews)

const closeTag = (tag: any) => {
  tagsViewStore.delView(tag)
  if (tag.path === route.path) {
    const remaining = tagsViewStore.visitedViews
    router.push(remaining[remaining.length - 1]?.path || '/dashboard')
  }
}
</script>

<style lang="scss" scoped>
.tags-view {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: #fff;
  border-bottom: 1px solid #eee;

  .el-tag {
    cursor: pointer;
  }
}
</style>
