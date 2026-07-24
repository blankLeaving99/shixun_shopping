<template>
  <div class="user-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>用户详情</span>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-descriptions title="基本信息" :column="4" border>
        <el-descriptions-item label="用户ID">{{ user.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user.phone }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ user.nickname }}</el-descriptions-item>
        <el-descriptions-item label="头像">
          <el-image v-if="user.avatar" :src="user.avatar" style="width: 60px; height: 60px" fit="cover" />
          <span v-else>暂无</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="user.status === 1 ? 'success' : 'danger'">
            {{ user.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="会员等级">{{ user.level }}</el-descriptions-item>
        <el-descriptions-item label="积分">{{ user.points }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ ['未知', '男', '女'][user.gender] || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="生日">{{ user.birthday || '-' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ user.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="mt-20">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="用户信息" name="info">
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="infoForm.nickname" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" />
            </el-form-item>
            <el-form-item label="性别">
              <el-select v-model="infoForm.gender">
                <el-option label="未知" :value="0" />
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="生日">
              <el-date-picker v-model="infoForm.birthday" type="date" value-format="YYYY-MM-DD" placeholder="请选择生日" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSaveInfo">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="订单记录" name="orders">
          <el-table :data="orders" v-loading="ordersLoading" border>
            <el-table-column prop="orderNo" label="订单号" min-width="200" />
            <el-table-column label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="订单金额" width="120">
              <template #default="{ row }">¥{{ row.payAmount }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewOrder(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="收货地址" name="addresses">
          <el-table :data="addresses" v-loading="addressesLoading" border>
            <el-table-column prop="receiver" label="收货人" width="120" />
            <el-table-column prop="phone" label="联系电话" width="140" />
            <el-table-column prop="address" label="收货地址" min-width="300" />
            <el-table-column label="默认地址" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.isDefault" type="success">是</el-tag>
                <el-tag v-else type="info">否</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="优惠券" name="coupons">
          <el-table :data="coupons" v-loading="couponsLoading" border>
            <el-table-column prop="couponName" label="优惠券名称" min-width="200" />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getCouponStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="expireTime" label="过期时间" width="180" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getUserDetail,
  updateUser,
  getUserOrders,
  getUserAddresses,
  getUserCoupons
} from '@/api/user'

const route = useRoute()
const router = useRouter()
const userId = Number(route.query.id)
const loading = ref(false)
const submitting = ref(false)
const activeTab = ref('info')

const user = ref<any>({})

const infoFormRef = ref<FormInstance>()
const infoForm = reactive({
  nickname: '',
  email: '',
  gender: 0,
  birthday: ''
})
const infoRules: FormRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const orders = ref<any[]>([])
const ordersLoading = ref(false)

const addresses = ref<any[]>([])
const addressesLoading = ref(false)

const coupons = ref<any[]>([])
const couponsLoading = ref(false)

const fetchUserDetail = async () => {
  loading.value = true
  try {
    const res: any = await getUserDetail(userId)
    user.value = res.data
    infoForm.nickname = res.data.nickname || ''
    infoForm.email = res.data.email || ''
    infoForm.gender = res.data.gender ?? 0
    infoForm.birthday = res.data.birthday || ''
  } finally {
    loading.value = false
  }
}

const fetchOrders = async () => {
  ordersLoading.value = true
  try {
    const res: any = await getUserOrders(userId)
    orders.value = res.data?.list || res.data || []
  } finally {
    ordersLoading.value = false
  }
}

const fetchAddresses = async () => {
  addressesLoading.value = true
  try {
    const res: any = await getUserAddresses(userId)
    addresses.value = res.data?.list || res.data || []
  } finally {
    addressesLoading.value = false
  }
}

const fetchCoupons = async () => {
  couponsLoading.value = true
  try {
    const res: any = await getUserCoupons(userId)
    coupons.value = res.data?.list || res.data || []
  } finally {
    couponsLoading.value = false
  }
}

const handleSaveInfo = async () => {
  const valid = await infoFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await updateUser(userId, { ...infoForm })
    ElMessage.success('保存成功')
    fetchUserDetail()
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.push('/user/list')
}

const viewOrder = (row: any) => {
  router.push(`/order/detail/${row.id}`)
}

const getOrderStatusType = (status: number): 'warning' | 'primary' | 'info' | 'success' | 'danger' => {
  const map: Record<number, 'warning' | 'primary' | 'info' | 'success' | 'danger'> = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger'
  }
  return map[status] || 'info'
}

const getCouponStatusType = (status: number): 'success' | 'info' | 'danger' => {
  const map: Record<number, 'success' | 'info' | 'danger'> = {
    0: 'success',
    1: 'info',
    2: 'danger'
  }
  return map[status] || 'info'
}

onMounted(() => {
  fetchUserDetail()
})

watch(activeTab, (tab) => {
  if (tab === 'orders' && !orders.value.length) {
    fetchOrders()
  } else if (tab === 'addresses' && !addresses.value.length) {
    fetchAddresses()
  } else if (tab === 'coupons' && !coupons.value.length) {
    fetchCoupons()
  }
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mt-20 {
  margin-top: 20px;
}
</style>
