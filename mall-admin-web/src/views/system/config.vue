<template>
  <div class="config-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统配置</span>
        </div>
      </template>

      <el-form :model="config" label-width="120px" v-loading="loading">
        <el-divider content-position="left">站点信息</el-divider>
        <el-form-item label="站点名称">
          <el-input v-model="config.siteName" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="站点Logo">
          <el-input v-model="config.siteLogo" placeholder="请输入Logo URL" />
        </el-form-item>
        <el-form-item label="备案号">
          <el-input v-model="config.siteIcp" placeholder="请输入ICP备案号" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="config.siteContact" placeholder="请输入联系方式" />
        </el-form-item>

        <el-divider content-position="left">交易设置</el-divider>
        <el-form-item label="订单超时(分钟)">
          <el-input-number v-model="config.orderTimeout" :min="1" :max="1440" />
        </el-form-item>
        <el-form-item label="自动收货(天)">
          <el-input-number v-model="config.autoReceiveDays" :min="1" :max="90" />
        </el-form-item>
        <el-form-item label="售后期限(天)">
          <el-input-number v-model="config.afterSaleDays" :min="1" :max="30" />
        </el-form-item>

        <el-divider content-position="left">上传设置</el-divider>
        <el-form-item label="图片大小限制(MB)">
          <el-input-number v-model="config.uploadMaxSize" :min="1" :max="20" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saving">保存配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)

const config = reactive({
  siteName: '',
  siteLogo: '',
  siteIcp: '',
  siteContact: '',
  orderTimeout: 30,
  autoReceiveDays: 15,
  afterSaleDays: 7,
  uploadMaxSize: 5
})

const fetchConfig = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/sys/config')
    Object.assign(config, res.data)
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    await request.post('/admin/sys/config', config)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchConfig()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
