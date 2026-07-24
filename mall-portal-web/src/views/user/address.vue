<template>
  <div class="address-page">
    <van-nav-bar title="收货地址" left-arrow @click-left="$router.back()" />

    <div class="address-list" v-if="addressList.length">
      <div class="address-item" v-for="item in addressList" :key="item.id" @click="selectAddress(item)">
        <div class="address-info">
          <div class="name-phone">
            <span class="name">{{ item.receiverName }}</span>
            <span class="phone">{{ item.receiverPhone }}</span>
            <van-tag v-if="item.isDefault" type="danger">默认</van-tag>
          </div>
          <div class="address">
            {{ item.province }}{{ item.city }}{{ item.district }}{{ item.detailAddress }}
          </div>
        </div>
        <div class="address-actions">
          <van-icon name="edit" @click.stop="handleEdit(item)" />
          <van-icon name="delete" @click.stop="handleDelete(item)" />
          <van-button v-if="!item.isDefault" size="small" @click.stop="handleSetDefault(item)">设为默认</van-button>
        </div>
      </div>
    </div>

    <van-empty v-else description="暂无收货地址" />

    <div class="add-btn">
      <van-button type="primary" block @click="handleAdd">新增收货地址</van-button>
    </div>

    <!-- 新增/编辑弹窗 -->
    <van-popup v-model:show="showEdit" position="bottom" round :style="{ maxHeight: '80%' }">
      <div class="edit-form">
        <div class="form-title">{{ editForm.id ? '编辑地址' : '新增地址' }}</div>
        <van-form @submit="onSubmit">
          <van-cell-group inset>
            <van-field v-model="editForm.receiverName" label="收货人" placeholder="请输入收货人姓名"
              :rules="[{ required: true, message: '请输入收货人姓名' }]" />
            <van-field v-model="editForm.receiverPhone" label="手机号" placeholder="请输入手机号"
              :rules="[{ required: true, message: '请输入手机号' }]" />
            <van-field v-model="editForm.province" label="省份" placeholder="请选择省份" readonly
              @click="openPicker('province')" />
            <van-field v-model="editForm.city" label="城市" placeholder="请选择城市" readonly
              @click="openPicker('city')" />
            <van-field v-model="editForm.district" label="区县" placeholder="请选择区县" readonly
              @click="openPicker('district')" />
            <van-field v-model="editForm.detailAddress" label="详细地址" placeholder="请输入详细地址"
              :rules="[{ required: true, message: '请输入详细地址' }]" />
            <van-field v-model="editForm.tag" label="标签" placeholder="如：家、公司、学校" />
            <van-cell title="设为默认地址">
              <template #right-icon>
                <van-switch v-model="editForm.isDefault" size="24" />
              </template>
            </van-cell>
          </van-cell-group>

          <div class="btn-group">
            <van-button block type="primary" native-type="submit">保存</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <AddressPicker ref="addressPickerRef" @confirm="onPickerConfirm" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import request from '@/utils/request'
import AddressPicker from '@/components/AddressPicker.vue'

const router = useRouter()
const route = useRoute()
const addressList = ref<any[]>([])
const showEdit = ref(false)
const isFromOrder = route.query.from === 'order'
const addressPickerRef = ref<InstanceType<typeof AddressPicker>>()

const editForm = reactive({
  id: undefined as number | undefined,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  tag: '',
  isDefault: false
})

const fetchList = async () => {
  const res: any = await request.get('/user/address/list')
  addressList.value = res.data || []
}

const handleAdd = () => {
  Object.assign(editForm, {
    id: undefined, receiverName: '', receiverPhone: '',
    province: '', city: '', district: '', detailAddress: '',
    tag: '', isDefault: false
  })
  showEdit.value = true
}

const handleEdit = (item: any) => {
  Object.assign(editForm, {
    ...item,
    isDefault: item.isDefault === 1
  })
  showEdit.value = true
}

const handleDelete = async (item: any) => {
  await showConfirmDialog({ title: '提示', message: '确定删除该地址吗？' })
  await request.delete(`/user/address/${item.id}`)
  showToast('删除成功')
  fetchList()
}

const handleSetDefault = async (item: any) => {
  await request.put(`/user/address/${item.id}/default`)
  showToast('设置成功')
  fetchList()
}

const selectAddress = (item: any) => {
  if (isFromOrder) {
    localStorage.setItem('selectedAddress', JSON.stringify(item))
    router.back()
  }
}

const onSubmit = async () => {
  const data = {
    ...editForm,
    isDefault: editForm.isDefault ? 1 : 0
  }

  if (editForm.id) {
    await request.put(`/user/address/${editForm.id}`, data)
  } else {
    await request.post('/user/address', data)
  }

  showToast('保存成功')
  showEdit.value = false
  fetchList()
}

const openPicker = () => {
  addressPickerRef.value?.open()
}

const onPickerConfirm = (data: { province: string; city: string; district: string }) => {
  editForm.province = data.province
  editForm.city = data.city
  editForm.district = data.district
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.address-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 70px;
}

.address-list {
  padding: 12px;
}

.address-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;

  .address-info {
    .name-phone {
      .name {
        font-weight: bold;
        margin-right: 8px;
      }

      .phone {
        color: #666;
        margin-right: 8px;
      }
    }

    .address {
      font-size: 13px;
      color: #666;
      margin-top: 8px;
      line-height: 1.4;
    }
  }

  .address-actions {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #f5f5f5;

    .van-icon {
      font-size: 18px;
      color: #999;
    }
  }
}

.add-btn {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
}

.edit-form {
  padding: 20px;

  .form-title {
    font-size: 18px;
    font-weight: bold;
    text-align: center;
    margin-bottom: 20px;
  }

  .btn-group {
    margin-top: 20px;
    padding: 0 16px;
  }
}
</style>
