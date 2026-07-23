<template>
  <div class="agreement-manage">
    <el-card>
      <template #header><span>协议管理</span></template>
      <el-tabs v-model="activeTab" @tab-click="fetchAgreement">
        <el-tab-pane label="用户协议" name="1" />
        <el-tab-pane label="隐私政策" name="2" />
      </el-tabs>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="20" /></el-form-item>
        <el-form-item label="版本"><el-input v-model="form.version" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSave">保存</el-button></el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
const activeTab = ref('1')
const form = reactive({ type: 1, title: '', content: '', version: '1.0' })
const fetchAgreement = async () => {
  const res: any = await request.get(`/admin/agreement/${activeTab.value}`)
  if (res.data) Object.assign(form, res.data)
}
const handleSave = async () => {
  form.type = Number(activeTab.value)
  await request.post('/admin/agreement', form)
  ElMessage.success('保存成功')
}
onMounted(() => fetchAgreement())
</script>
