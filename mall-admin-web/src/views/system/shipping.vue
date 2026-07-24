<template>
  <div class="shipping-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运费模板</span>
          <el-button type="primary" @click="handleAdd">新增模板</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="模板名称" width="150" />
        <el-table-column label="计费方式" width="100">
          <template #default="{ row }">
            {{ { 1: '按件', 2: '按重量', 3: '按体积' }[row.chargeType] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="首费" width="100">
          <template #default="{ row }">¥{{ row.firstFee }}</template>
        </el-table-column>
        <el-table-column label="续费" width="100">
          <template #default="{ row }">¥{{ row.addFee }}</template>
        </el-table-column>
        <el-table-column label="包邮金额" width="100">
          <template #default="{ row }">
            {{ row.freeAmount > 0 ? '满¥' + row.freeAmount + '包邮' : '不包邮' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleRegions(row)">地区配置</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑模板弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="计费方式">
          <el-radio-group v-model="form.chargeType">
            <el-radio :value="1">按件</el-radio>
            <el-radio :value="2">按重量(g)</el-radio>
            <el-radio :value="3">按体积(cm³)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="首费">
          <el-input-number v-model="form.firstFee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="首件/重/体">
          <el-input-number v-model="form.firstCount" :min="1" />
        </el-form-item>
        <el-form-item label="续费">
          <el-input-number v-model="form.addFee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="续件/重/体">
          <el-input-number v-model="form.addCount" :min="1" />
        </el-form-item>
        <el-form-item label="免邮金额">
          <el-input-number v-model="form.freeAmount" :min="0" :precision="2" />
          <span style="margin-left: 8px; color: #999">0表示不免邮</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 地区配置弹窗 -->
    <el-dialog v-model="regionDialogVisible" title="地区配置" width="700px">
      <div class="region-section">
        <h4>包邮地区</h4>
        <el-select v-model="freeRegions" multiple filterable placeholder="选择包邮地区" style="width: 100%">
          <el-option v-for="item in provinceOptions" :key="item.code" :label="item.name" :value="item.code" />
        </el-select>
      </div>
      <div class="region-section">
        <h4>不配送地区</h4>
        <el-select v-model="notDeliverRegions" multiple filterable placeholder="选择不配送地区" style="width: 100%">
          <el-option v-for="item in provinceOptions" :key="item.code" :label="item.name" :value="item.code" />
        </el-select>
      </div>
      <template #footer>
        <el-button @click="regionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRegions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getShippingTemplates,
  saveShippingTemplate,
  deleteShippingTemplate,
  getShippingRegions,
  saveShippingRegions
} from '@/api/system'

const loading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const regionDialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  chargeType: 1,
  firstFee: 10,
  firstCount: 1,
  addFee: 5,
  addCount: 1,
  freeAmount: 99,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑模板' : '新增模板')

const currentTemplateId = ref<number>(0)
const freeRegions = ref<string[]>([])
const notDeliverRegions = ref<string[]>([])

const provinceOptions = [
  { code: '110000', name: '北京市' },
  { code: '120000', name: '天津市' },
  { code: '130000', name: '河北省' },
  { code: '140000', name: '山西省' },
  { code: '150000', name: '内蒙古自治区' },
  { code: '210000', name: '辽宁省' },
  { code: '220000', name: '吉林省' },
  { code: '230000', name: '黑龙江省' },
  { code: '310000', name: '上海市' },
  { code: '320000', name: '江苏省' },
  { code: '330000', name: '浙江省' },
  { code: '340000', name: '安徽省' },
  { code: '350000', name: '福建省' },
  { code: '360000', name: '江西省' },
  { code: '370000', name: '山东省' },
  { code: '410000', name: '河南省' },
  { code: '420000', name: '湖北省' },
  { code: '430000', name: '湖南省' },
  { code: '440000', name: '广东省' },
  { code: '450000', name: '广西壮族自治区' },
  { code: '460000', name: '海南省' },
  { code: '500000', name: '重庆市' },
  { code: '510000', name: '四川省' },
  { code: '520000', name: '贵州省' },
  { code: '530000', name: '云南省' },
  { code: '540000', name: '西藏自治区' },
  { code: '610000', name: '陕西省' },
  { code: '620000', name: '甘肃省' },
  { code: '630000', name: '青海省' },
  { code: '640000', name: '宁夏回族自治区' },
  { code: '650000', name: '新疆维吾尔自治区' }
]

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await getShippingTemplates()
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, {
    id: undefined, name: '', chargeType: 1,
    firstFee: 10, firstCount: 1, addFee: 5, addCount: 1, freeAmount: 99, status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await deleteShippingTemplate(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  await saveShippingTemplate(form)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

const handleRegions = async (row: any) => {
  currentTemplateId.value = row.id
  const res: any = await getShippingRegions(row.id)
  const regions = res.data || []
  freeRegions.value = regions.filter((r: any) => r.regionType === 1).map((r: any) => {
    try { return JSON.parse(r.regions) } catch { return [] }
  }).flat()
  notDeliverRegions.value = regions.filter((r: any) => r.regionType === 2).map((r: any) => {
    try { return JSON.parse(r.regions) } catch { return [] }
  }).flat()
  regionDialogVisible.value = true
}

const handleSaveRegions = async () => {
  const regions: any[] = []
  if (freeRegions.value.length > 0) {
    regions.push({
      templateId: currentTemplateId.value,
      regionType: 1,
      regions: JSON.stringify(freeRegions.value)
    })
  }
  if (notDeliverRegions.value.length > 0) {
    regions.push({
      templateId: currentTemplateId.value,
      regionType: 2,
      regions: JSON.stringify(notDeliverRegions.value)
    })
  }
  await saveShippingRegions(currentTemplateId.value, regions)
  ElMessage.success('保存成功')
  regionDialogVisible.value = false
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.region-section {
  margin-bottom: 20px;

  h4 {
    margin-bottom: 10px;
    color: #606266;
  }
}
</style>
