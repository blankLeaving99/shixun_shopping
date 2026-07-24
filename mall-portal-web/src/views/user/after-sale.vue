<template>
  <div class="after-sale-page">
    <van-nav-bar title="售后详情" left-arrow @click-left="$router.back()" />

    <div class="status-banner" :class="'status-' + afterSale.status">
      <van-icon :name="statusIcon" size="40" />
      <span class="status-text">{{ statusText }}</span>
    </div>

    <van-cell-group inset class="info-section">
      <van-cell title="售后单号" :value="afterSale.afterSaleNo" />
      <van-cell title="售后类型" :value="afterSale.type === 1 ? '仅退款' : '退货退款'" />
      <van-cell title="售后原因" :value="afterSale.reason" />
      <van-cell title="问题描述" :value="afterSale.description" />
      <van-cell title="退款金额">
        <template #value>
          <span style="color: #f44336">¥{{ afterSale.refundAmount }}</span>
        </template>
      </van-cell>
      <van-cell title="申请时间" :value="afterSale.createTime" />
    </van-cell-group>

    <div class="actions" v-if="afterSale.status === 1 && afterSale.type === 2">
      <van-button type="primary" block @click="handleReturn(afterSale.id)">填写退货单号</van-button>
    </div>

    <van-popup v-model:show="showReturnDialog" position="bottom" round>
      <div class="return-form">
        <div class="form-title">填写退货物流</div>
        <van-field v-model="returnForm.trackingCompany" label="快递公司" placeholder="请输入快递公司" />
        <van-field v-model="returnForm.trackingNo" label="快递单号" placeholder="请输入快递单号" />
        <div class="form-actions">
          <van-button type="primary" block @click="submitReturn">提交</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import request from '@/utils/request'
import { shipAfterSale } from '@/api/after-sale'

const route = useRoute()
const afterSale = ref<any>({})
const showReturnDialog = ref(false)
const returnForm = reactive({ trackingCompany: '', trackingNo: '' })
const currentAfterSaleId = ref(0)

const statusText = computed(() => {
  const map: Record<number, string> = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝',
    3: '用户寄回',
    4: '商家确认',
    5: '已完成',
    6: '已取消'
  }
  return map[afterSale.value.status] || '未知'
})

const statusIcon = computed(() => {
  const map: Record<number, string> = {
    0: 'clock-o',
    1: 'passed',
    2: 'close',
    3: 'logistics',
    4: 'logistics',
    5: 'passed',
    6: 'close'
  }
  return map[afterSale.value.status] || 'info-o'
})

const fetchDetail = async () => {
  try {
    const res: any = await request.get(`/after-sale/${route.params.id}`)
    afterSale.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const handleReturn = (id: number) => {
  currentAfterSaleId.value = id
  returnForm.trackingCompany = ''
  returnForm.trackingNo = ''
  showReturnDialog.value = true
}

const submitReturn = async () => {
  if (!returnForm.trackingCompany || !returnForm.trackingNo) {
    showToast('请填写完整信息')
    return
  }
  await shipAfterSale(currentAfterSaleId.value, returnForm.trackingCompany, returnForm.trackingNo)
  showSuccessToast('提交成功')
  showReturnDialog.value = false
  fetchDetail()
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.after-sale-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.status-banner {
  display: flex;
  align-items: center;
  padding: 30px 20px;
  color: #fff;

  &.status-0 { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
  &.status-1 { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
  &.status-2 { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
  &.status-3 { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
  &.status-5 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }

  .status-text {
    font-size: 18px;
    font-weight: bold;
    margin-left: 12px;
  }
}

.info-section {
  margin: 12px;
}

.actions {
  padding: 16px;
}

.return-form {
  padding: 20px;

  .form-title {
    font-size: 18px;
    font-weight: bold;
    text-align: center;
    margin-bottom: 20px;
  }

  .form-actions {
    margin-top: 20px;
    padding: 0 16px;
  }
}
</style>
