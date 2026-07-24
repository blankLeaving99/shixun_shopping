<template>
  <div class="product-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑商品' : '新增商品' }}</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="商品名称" prop="spuName">
          <el-input v-model="form.spuName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subTitle" placeholder="请输入副标题" />
        </el-form-item>
        <el-form-item label="选择分类" prop="categoryId">
          <el-cascader
            v-model="form.categoryId"
            :options="categoryOptions"
            :props="{ value: 'id', label: 'name', children: 'children' }"
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="选择品牌" prop="brandId">
          <el-select v-model="form.brandId" placeholder="请选择品牌">
            <el-option v-for="item in brandOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">提交审核</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider content-position="left">规格信息</el-divider>

        <div v-for="(spec, index) in specs" :key="index" class="spec-row">
          <el-form-item label="规格名称" :prop="'specs.' + index + '.name'">
            <div style="display: flex; gap: 10px; width: 100%;">
              <el-input v-model="spec.name" placeholder="如：颜色、尺寸" style="width: 200px;" />
              <el-input v-model="spec.valuesStr" placeholder="规格值，逗号分隔" style="flex: 1;" @blur="generateSkus" />
              <el-button type="danger" :icon="Delete" circle @click="removeSpec(index)" />
            </div>
          </el-form-item>
        </div>

        <el-form-item>
          <el-button type="primary" plain @click="addSpec">+ 添加规格</el-button>
        </el-form-item>

        <div v-if="skuList.length > 0">
          <el-divider content-position="left">SKU 列表</el-divider>
          <el-table :data="skuList" border style="width: 100%">
            <el-table-column label="规格组合" min-width="200">
              <template #default="{ row }">
                <span>{{ row.specText }}</span>
              </template>
            </el-table-column>
            <el-table-column label="价格(元)" width="160">
              <template #default="{ row }">
                <el-input-number v-model="row.price" :min="0" :precision="2" size="small" controls-position="right" />
              </template>
            </el-table-column>
            <el-table-column label="库存" width="140">
              <template #default="{ row }">
                <el-input-number v-model="row.stock" :min="0" size="small" controls-position="right" />
              </template>
            </el-table-column>
            <el-table-column label="SKU编码" width="180">
              <template #default="{ row }">
                <el-input v-model="row.skuCode" placeholder="自动生成" size="small" />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <el-form-item style="margin-top: 20px;">
          <el-button type="primary" @click="handleSubmit">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { getProductDetail, addProduct, updateProduct, getCategoryTree, getBrandList } from '@/api/product'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: undefined as number | undefined,
  spuName: '',
  subTitle: '',
  categoryId: null,
  brandId: null,
  status: 0
})

const rules = {
  spuName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const categoryOptions = ref<any[]>([])
const brandOptions = ref<any[]>([])

interface SpecItem {
  name: string
  valuesStr: string
  values: string[]
}

interface SkuItem {
  specText: string
  specs: Record<string, string>
  price: number
  stock: number
  skuCode: string
}

const specs = ref<SpecItem[]>([])
const skuList = ref<SkuItem[]>([])

const addSpec = () => {
  specs.value.push({ name: '', valuesStr: '', values: [] })
}

const removeSpec = (index: number) => {
  specs.value.splice(index, 1)
  generateSkus()
}

const generateSkus = () => {
  const validSpecs = specs.value.filter(s => s.name && s.valuesStr)
  if (validSpecs.length === 0) {
    skuList.value = []
    return
  }

  const parsedSpecs = validSpecs.map(s => ({
    name: s.name,
    values: s.valuesStr.split(/[,，]/).map(v => v.trim()).filter(Boolean)
  }))

  // Cartesian product of spec values
  let combinations: Record<string, string>[] = [{}]
  for (const spec of parsedSpecs) {
    const newCombinations: Record<string, string>[] = []
    for (const combo of combinations) {
      for (const val of spec.values) {
        newCombinations.push({ ...combo, [spec.name]: val })
      }
    }
    combinations = newCombinations
  }

  // Preserve existing SKU data where spec combination matches
  const existingMap = new Map<string, SkuItem>()
  for (const sku of skuList.value) {
    existingMap.set(sku.specText, sku)
  }

  skuList.value = combinations.map((combo, index) => {
    const specText = Object.entries(combo).map(([k, v]) => `${k}: ${v}`).join(' / ')
    const existing = existingMap.get(specText)
    return {
      specText,
      specs: combo,
      price: existing?.price ?? 0,
      stock: existing?.stock ?? 0,
      skuCode: existing?.skuCode ?? `${form.spuName ? form.spuName.substring(0, 6) : 'SKU'}-${String(index + 1).padStart(3, '0')}`
    }
  })
}

const fetchCategories = async () => {
  try {
    const res: any = await getCategoryTree()
    categoryOptions.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const fetchBrands = async () => {
  try {
    const res: any = await getBrandList({ page: 1, pageSize: 200 })
    brandOptions.value = res.data.list
  } catch (error) {
    console.error(error)
  }
}

const fetchDetail = async () => {
  if (route.params.id) {
    try {
      const res: any = await getProductDetail(Number(route.params.id))
      Object.assign(form, res.data)
      if (res.data.skuList && res.data.skuList.length > 0) {
        skuList.value = res.data.skuList
      }
    } catch (error) {
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  const submitData = {
    ...form,
    skuList: skuList.value.map(sku => ({
      specs: sku.specs,
      price: sku.price,
      stock: sku.stock,
      skuCode: sku.skuCode
    }))
  }
  if (isEdit.value) {
    await updateProduct(form.id!, submitData)
  } else {
    await addProduct(submitData)
  }
  ElMessage.success('保存成功')
  router.push('/product/list')
}

const handleCancel = () => {
  router.push('/product/list')
}

onMounted(() => {
  fetchCategories()
  fetchBrands()
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.spec-row {
  margin-bottom: 0;
}
</style>
