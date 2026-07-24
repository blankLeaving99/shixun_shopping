<template>
  <div class="shop-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>店铺详情</span>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-descriptions title="基本信息" :column="3" border>
        <el-descriptions-item label="店铺ID">{{ shop.id }}</el-descriptions-item>
        <el-descriptions-item label="店铺名称">{{ shop.shopName }}</el-descriptions-item>
        <el-descriptions-item label="店铺Logo">
          <el-image v-if="shop.shopLogo" :src="shop.shopLogo" style="width: 60px; height: 60px" fit="cover" />
          <span v-else>暂无</span>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ shop.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ shop.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="shop.status === 1 ? 'success' : 'danger'">
            {{ shop.status === 1 ? '正常' : '关闭' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="店铺地址" :span="3">{{ shop.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="店铺简介" :span="3">{{ shop.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ shop.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ shop.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="mt-20">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="店铺信息" name="info">
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="店铺名称" prop="shopName">
              <el-input v-model="infoForm.shopName" />
            </el-form-item>
            <el-form-item label="店铺Logo">
              <el-input v-model="infoForm.shopLogo" placeholder="请输入Logo图片URL" />
            </el-form-item>
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="infoForm.contactName" />
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="infoForm.contactPhone" />
            </el-form-item>
            <el-form-item label="店铺地址" prop="address">
              <el-input v-model="infoForm.address" />
            </el-form-item>
            <el-form-item label="店铺简介">
              <el-input v-model="infoForm.description" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSaveInfo">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="店铺商品" name="products">
          <el-table :data="products" v-loading="productsLoading" border>
            <el-table-column prop="id" label="商品ID" width="80" />
            <el-table-column prop="productName" label="商品名称" min-width="200" show-overflow-tooltip />
            <el-table-column label="价格" width="120">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="店铺订单" name="orders">
          <el-table :data="orders" v-loading="ordersLoading" border>
            <el-table-column prop="orderNo" label="订单号" min-width="200" />
            <el-table-column label="订单金额" width="120">
              <template #default="{ row }">¥{{ row.payAmount }}</template>
            </el-table-column>
            <el-table-column label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180" />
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
import { getShopDetail, updateShop } from '@/api/shop'

const route = useRoute()
const router = useRouter()
const shopId = Number(route.query.id)
const loading = ref(false)
const submitting = ref(false)
const activeTab = ref('info')

const shop = ref<any>({})

const infoFormRef = ref<FormInstance>()
const infoForm = reactive({
  shopName: '',
  shopLogo: '',
  contactName: '',
  contactPhone: '',
  address: '',
  description: ''
})
const infoRules: FormRules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const products = ref<any[]>([])
const productsLoading = ref(false)

const orders = ref<any[]>([])
const ordersLoading = ref(false)

const fetchShopDetail = async () => {
  loading.value = true
  try {
    const res: any = await getShopDetail(shopId)
    shop.value = res.data
    infoForm.shopName = res.data.shopName || ''
    infoForm.shopLogo = res.data.shopLogo || ''
    infoForm.contactName = res.data.contactName || ''
    infoForm.contactPhone = res.data.contactPhone || ''
    infoForm.address = res.data.address || ''
    infoForm.description = res.data.description || ''
  } finally {
    loading.value = false
  }
}

const handleSaveInfo = async () => {
  const valid = await infoFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await updateShop(shopId, { ...infoForm })
    ElMessage.success('保存成功')
    fetchShopDetail()
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.push('/shop/list')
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

onMounted(() => {
  fetchShopDetail()
})

watch(activeTab, (tab) => {
  if (tab === 'products' && !products.value.length) {
    // 店铺商品数据可通过后续扩展API获取
  } else if (tab === 'orders' && !orders.value.length) {
    // 店铺订单数据可通过后续扩展API获取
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
