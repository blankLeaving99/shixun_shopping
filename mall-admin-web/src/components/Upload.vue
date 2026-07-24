<template>
  <div class="upload-box">
    <el-upload
      v-bind="$attrs"
      :action="action"
      :headers="headers"
      :on-success="handleSuccess"
      :on-error="handleError"
      list-type="picture-card"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'

interface Props {
  action?: string
}

const props = withDefaults(defineProps<Props>(), {
  action: '/api/admin/upload'
})

const emit = defineEmits<{
  (e: 'success', url: string): void
}>()

const headers = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const handleSuccess = (res: any) => {
  if (res.code === 200) {
    emit('success', res.data.url || res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleError = () => {
  ElMessage.error('上传失败，请重试')
}
</script>
