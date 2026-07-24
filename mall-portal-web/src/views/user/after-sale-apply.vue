<template>
  <div class="after-sale-apply-page">
    <van-nav-bar title="申请售后" left-arrow @click-left="$router.back()" />

    <van-form @submit="onSubmit">
      <van-cell-group inset class="form-group">
        <van-field
          v-model="form.orderNo"
          label="订单号"
          placeholder="请输入订单号"
          :rules="[{ required: true, message: '请输入订单号' }]"
        />

        <van-cell title="售后类型" required>
          <template #right-icon>
            <van-radio-group v-model="form.type" direction="horizontal">
              <van-radio name="1">仅退款</van-radio>
              <van-radio name="2">退货退款</van-radio>
              <van-radio name="3">换货</van-radio>
            </van-radio-group>
          </template>
        </van-cell>

        <van-field
          v-model="form.reason"
          label="售后原因"
          placeholder="请输入售后原因"
          :rules="[{ required: true, message: '请输入售后原因' }]"
        />

        <van-field
          v-model="form.description"
          label="问题描述"
          type="textarea"
          rows="3"
          placeholder="请详细描述问题"
          :rules="[{ required: true, message: '请输入问题描述' }]"
        />

        <van-field
          v-model="form.refundAmount"
          label="退款金额"
          type="number"
          placeholder="请输入退款金额"
          :rules="[{ required: true, message: '请输入退款金额' }]"
        />
      </van-cell-group>

      <div class="btn-group">
        <van-button block type="primary" native-type="submit" :loading="submitting">
          提交申请
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { applyAfterSale } from '@/api/after-sale'

const router = useRouter()
const submitting = ref(false)

const form = reactive({
  orderNo: '',
  type: '1',
  reason: '',
  description: '',
  refundAmount: ''
})

const onSubmit = async () => {
  submitting.value = true
  try {
    await applyAfterSale({
      orderNo: form.orderNo,
      type: Number(form.type),
      reason: form.reason,
      description: form.description,
      refundAmount: Number(form.refundAmount)
    })
    showToast('提交成功')
    router.push('/user/after-sale-list')
  } catch {
    // 错误已在 request 拦截器处理
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.after-sale-apply-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.form-group {
  margin-top: 12px;
}

.btn-group {
  padding: 20px 16px;
}
</style>
