<template>
  <el-pagination
    v-if="total > 0"
    v-bind="$attrs"
    :current-page="page"
    :page-size="pageSize"
    :total="total"
    :page-sizes="pageSizes"
    layout="total, sizes, prev, pager, next, jumper"
    background
    @current-change="onCurrentChange"
    @size-change="onSizeChange"
  />
</template>

<script setup lang="ts">
interface Props {
  total: number
  page?: number
  pageSize?: number
  pageSizes?: number[]
}

const props = withDefaults(defineProps<Props>(), {
  page: 1,
  pageSize: 10,
  pageSizes: () => [10, 20, 50, 100]
})

const emit = defineEmits<{
  (e: 'update:page', val: number): void
  (e: 'update:pageSize', val: number): void
  (e: 'change', data: { page: number; pageSize: number }): void
}>()

const onCurrentChange = (val: number) => {
  emit('update:page', val)
  emit('change', { page: val, pageSize: props.pageSize })
}

const onSizeChange = (val: number) => {
  emit('update:pageSize', val)
  emit('update:page', 1)
  emit('change', { page: 1, pageSize: val })
}
</script>
