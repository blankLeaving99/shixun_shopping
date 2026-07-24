<template>
  <div class="page">
    <van-nav-bar title="账号注销" left-arrow @click-left="$router.back()" />

    <div v-if="cancelInfo && cancelInfo.status === 0" class="card">
      <van-cell title="注销状态" value="冷静期中" />
      <van-cell title="申请时间" :value="cancelInfo.cancelTime" />
      <van-cell title="自动注销时间" :value="cancelInfo.expireTime" />
      <van-notice-bar left-icon="info-o" wrapable text="注销冷静期为7天，期间您可随时取消注销申请。冷静期结束后账号将被冻结。" style="margin-bottom: 16px;" />
      <van-button type="danger" block :loading="loading" @click="revokeCancel">取消注销申请</van-button>
    </div>

    <div v-else>
      <van-notice-bar left-icon="warning-o" wrapable text="账号注销后，以下数据将被处理：待收货订单将被关闭、优惠券将被作废、未提现积分将被清除。此操作不可逆。" style="margin-bottom: 16px;" />
      <van-cell-group inset>
        <van-cell title="待处理订单" value="关闭并退款" />
        <van-cell title="优惠券" value="全部作废" />
        <van-cell title="积分" value="全部清除" />
        <van-cell title="冷静期" value="7天" />
      </van-cell-group>
      <div style="margin: 16px;">
        <van-button type="danger" block :loading="loading" @click="applyCancel">申请注销</van-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showSuccessToast, showConfirmDialog } from 'vant'
import axios from 'axios'

const cancelInfo = ref<any>(null)
const loading = ref(false)

const loadInfo = async () => {
  const { data } = await axios.get('/api/portal/account/cancel/info')
  cancelInfo.value = data.data
}

const applyCancel = async () => {
  await showConfirmDialog({ title: '确认注销', message: '注销后账号将被冻结，7天冷静期后正式注销，期间可随时取消。' })
  loading.value = true
  try {
    await axios.post('/api/portal/account/cancel/apply')
    showSuccessToast('申请已提交')
    loadInfo()
  } finally {
    loading.value = false
  }
}

const revokeCancel = async () => {
  loading.value = true
  try {
    await axios.post('/api/portal/account/cancel/revoke')
    showSuccessToast('已取消')
    loadInfo()
  } finally {
    loading.value = false
  }
}

onMounted(loadInfo)
</script>
