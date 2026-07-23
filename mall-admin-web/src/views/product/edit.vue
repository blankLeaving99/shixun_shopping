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
        <el-form-item>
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
import { getProductDetail, addProduct, updateProduct, getCategoryTree } from '@/api/product'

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

const fetchCategories = async () => {
  try {
    const res: any = await getCategoryTree()
    categoryOptions.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const fetchDetail = async () => {
  if (route.params.id) {
    try {
      const res: any = await getProductDetail(Number(route.params.id))
      Object.assign(form, res.data)
    } catch (error) {
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  if (isEdit.value) {
    await updateProduct(form.id!, form)
  } else {
    await addProduct(form)
  }
  ElMessage.success('保存成功')
  router.push('/product/list')
}

const handleCancel = () => {
  router.push('/product/list')
}

onMounted(() => {
  fetchCategories()
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
