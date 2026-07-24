<template>
  <el-tree-select
    v-bind="$attrs"
    :data="data"
    :props="defaultProps"
    node-key="id"
    :value="modelValue"
    @change="handleChange"
  />
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  modelValue?: any
  data: any[]
  props?: Record<string, any>
}>(), {
  props: () => ({
    label: 'name',
    children: 'children'
  })
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: any): void
}>()

const defaultProps = props.props

const handleChange = (val: any) => {
  emit('update:modelValue', val)
}
</script>
