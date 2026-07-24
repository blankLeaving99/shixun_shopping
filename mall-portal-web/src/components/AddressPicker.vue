<template>
  <van-popup v-model:show="show" position="bottom" round>
    <van-picker
      :columns="columns"
      :loading="loading"
      @confirm="onConfirm"
      @cancel="show = false"
      @change="onColumnChange"
    />
  </van-popup>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { areaList } from '@vant/area-data'

const props = defineProps<{
  modelValue?: string[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: string[]): void
  (e: 'confirm', data: { province: string; city: string; district: string; provinceCode: string; cityCode: string; districtCode: string }): void
}>()

const show = ref(false)
const loading = ref(false)

// 选中的省市区 code
const selectedProvinceCode = ref('')
const selectedCityCode = ref('')
const selectedDistrictCode = ref('')

// 三列数据
const provinceList = ref<{ text: string; value: string }[]>([])
const cityList = ref<{ text: string; value: string }[]>([])
const districtList = ref<{ text: string; value: string }[]>([])

// 三级联动数据映射
const provinceMap: Record<string, string> = (areaList as any).province_list || {}
const cityMap: Record<string, string> = (areaList as any).city_list || {}
const districtMap: Record<string, string> = (areaList as any).county_list || {}

// 市→按省前缀分组: "1100" → cities starting with "11"
const cityByProvince: Record<string, { text: string; value: string }[]> = {}
Object.keys(cityMap).forEach(code => {
  const prefix = code.slice(0, 2)
  if (!cityByProvince[prefix]) cityByProvince[prefix] = []
  cityByProvince[prefix].push({ text: cityMap[code], value: code })
})

// 区→按市前缀分组: "1101" → districts starting with "1101"
const districtByCity: Record<string, { text: string; value: string }[]> = {}
Object.keys(districtMap).forEach(code => {
  const prefix = code.slice(0, 4)
  if (!districtByCity[prefix]) districtByCity[prefix] = []
  districtByCity[prefix].push({ text: districtMap[code], value: code })
})

// 初始化省份列表
const initProvinces = () => {
  provinceList.value = Object.keys(provinceMap).map(code => ({
    text: provinceMap[code],
    value: code
  }))
}

// 根据省 code 加载城市列表
const loadCities = (provinceCode: string) => {
  const prefix = provinceCode.slice(0, 2)
  cityList.value = cityByProvince[prefix] || []
  districtList.value = []
}

// 根据市 code 加载区列表
const loadDistricts = (cityCode: string) => {
  const prefix = cityCode.slice(0, 4)
  districtList.value = districtByCity[prefix] || []
}

// picker columns
const columns = ref<any[]>([])

const buildColumns = () => {
  columns.value = [provinceList.value, cityList.value, districtList.value]
}

// 打开时初始化
const open = () => {
  initProvinces()
  // 如果有初始值，定位到对应位置
  if (props.modelValue && props.modelValue.length >= 1) {
    const [pCode, cCode, dCode] = props.modelValue
    selectedProvinceCode.value = pCode
    loadCities(pCode)
    if (cCode) {
      selectedCityCode.value = cCode
      loadDistricts(cCode)
    }
    if (dCode) {
      selectedDistrictCode.value = dCode
    }
  } else {
    // 默认选第一个省
    if (provinceList.value.length > 0) {
      selectedProvinceCode.value = provinceList.value[0].value
      loadCities(provinceList.value[0].value)
      if (cityList.value.length > 0) {
        selectedCityCode.value = cityList.value[0].value
        loadDistricts(cityList.value[0].value)
      }
    }
  }
  buildColumns()
  show.value = true
}

// column change handler — 级联更新
const onColumnChange = (picker: any, values: any[], index: number) => {
  if (index === 0) {
    // 省变了 → 重新加载市和区
    const provinceCode = values[0]
    selectedProvinceCode.value = provinceCode
    selectedCityCode.value = ''
    selectedDistrictCode.value = ''
    loadCities(provinceCode)
    if (cityList.value.length > 0) {
      selectedCityCode.value = cityList.value[0].value
      loadDistricts(cityList.value[0].value)
      if (districtList.value.length > 0) {
        selectedDistrictCode.value = districtList.value[0].value
      }
    }
    buildColumns()
    // 重置 picker 的第1、2列选中项
    picker.setColumnIndex(1, 0)
    picker.setColumnIndex(2, 0)
  } else if (index === 1) {
    // 市变了 → 重新加载区
    const cityCode = values[1]
    selectedCityCode.value = cityCode
    selectedDistrictCode.value = ''
    loadDistricts(cityCode)
    if (districtList.value.length > 0) {
      selectedDistrictCode.value = districtList.value[0].value
    }
    buildColumns()
    picker.setColumnIndex(2, 0)
  } else if (index === 2) {
    selectedDistrictCode.value = values[2]
  }
}

// 确认选择
const onConfirm = (values: any[]) => {
  const pCode = values[0]
  const cCode = values[1]
  const dCode = values[2]

  const pName = provinceMap[pCode] || ''
  const cName = cityMap[cCode] || ''
  const dName = districtMap[dCode] || ''

  emit('update:modelValue', [pCode, cCode, dCode])
  emit('confirm', {
    province: pName,
    city: cName,
    district: dName,
    provinceCode: pCode,
    cityCode: cCode,
    districtCode: dCode
  })
  show.value = false
}

defineExpose({ open })
</script>
