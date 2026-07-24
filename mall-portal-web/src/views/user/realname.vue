<template>
  <div class="page">
    <van-nav-bar title="实名认证" left-arrow @click-left="$router.back()" />

    <div v-if="info" class="card">
      <van-cell title="姓名" :value="info.realName" />
      <van-cell title="身份证号" :value="info.idCard" />
      <van-cell title="状态">
        <template #value>
          <van-tag v-if="info.status === 0" type="warning">待审核</van-tag>
          <van-tag v-else-if="info.status === 1" type="success">已通过</van-tag>
          <van-tag v-else-if="info.status === 2" type="danger">已拒绝</van-tag>
        </template>
      </van-cell>
      <van-cell v-if="info.status === 2 && info.rejectReason" title="拒绝原因" :value="info.rejectReason" />
    </div>

    <div v-if="!info || info.status === 2" class="form">
      <van-field v-model="form.realName" label="真实姓名" placeholder="请输入真实姓名" />
      <van-field v-model="form.idCard" label="身份证号" placeholder="请输入18位身份证号" maxlength="18" />
      <div style="margin: 16px;">
        <van-button type="primary" block :loading="loading" @click="submit">提交认证</van-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showSuccessToast } from 'vant'
import axios from 'axios'

const info = ref<any>(null)
const loading = ref(false)
const form = ref({ realName: '', idCard: '' })

const loadInfo = async () => {
  const { data } = await axios.get('/api/portal/account/realname/info')
  info.value = data.data
}

const submit = async () => {
  if (!form.value.realName || !form.value.idCard) return
  loading.value = true
  try {
    await axios.post('/api/portal/account/realname/apply', form.value)
    showSuccessToast('提交成功')
    loadInfo()
  } finally {
    loading.value = false
  }
}

onMounted(loadInfo)
</script>
