<template>
  <div class="merchant-apply">
    <van-nav-bar title="商家入驻" left-arrow @click-left="$router.back()" />

    <!-- 已申请状态 -->
    <div class="apply-status" v-if="applyInfo">
      <van-result
        :icon="statusConfig[applyInfo.status]?.icon"
        :title="statusConfig[applyInfo.status]?.title"
        :sub-title="statusConfig[applyInfo.status]?.desc"
      />
      <div class="status-detail" v-if="applyInfo.status === 2">
        <van-cell-group inset>
          <van-cell title="驳回原因" :value="applyInfo.rejectReason" />
          <van-cell title="申请时间" :value="applyInfo.createTime" />
        </van-cell-group>
      </div>
    </div>

    <!-- 申请表单 -->
    <div class="apply-form" v-else>
      <div class="form-title">请填写入驻信息</div>
      <van-form @submit="handleSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.shopName"
            label="店铺名称"
            placeholder="请输入店铺名称"
            :rules="[{ required: true, message: '请输入店铺名称' }]"
          />
          <van-field
            v-model="form.contactName"
            label="联系人"
            placeholder="请输入联系人姓名"
            :rules="[{ required: true, message: '请输入联系人' }]"
          />
          <van-field
            v-model="form.contactPhone"
            type="tel"
            label="联系电话"
            placeholder="请输入联系电话"
            :rules="[{ required: true, message: '请输入联系电话' }]"
          />
          <van-field
            v-model="form.contactEmail"
            label="邮箱"
            placeholder="请输入邮箱"
            :rules="[
              { required: true, message: '请输入邮箱' },
              { pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '邮箱格式不正确' }
            ]"
          />
          <van-field name="shopType" label="经营类型">
            <template #input>
              <van-radio-group v-model="form.shopType" direction="horizontal">
                <van-radio name="personal">个人</van-radio>
                <van-radio name="enterprise">企业</van-radio>
              </van-radio-group>
            </template>
          </van-field>
          <van-field
            v-if="form.shopType === 'enterprise'"
            v-model="form.companyName"
            label="公司名称"
            placeholder="请输入公司名称"
            :rules="form.shopType === 'enterprise' ? [{ required: true, message: '请输入公司名称' }] : []"
          />
          <van-field
            v-if="form.shopType === 'enterprise'"
            v-model="form.businessLicense"
            label="营业执照号"
            placeholder="请输入营业执照号"
          />
          <van-field
            v-model="form.businessScope"
            label="经营范围"
            type="textarea"
            placeholder="请描述您的经营范围"
            rows="3"
            autosize
          />
        </van-cell-group>

        <!-- 资质上传 -->
        <div class="upload-section">
          <div class="section-title">资质上传</div>
          <van-cell-group inset>
            <div class="upload-item">
              <div class="upload-label">身份证正面</div>
              <van-uploader
                v-model="form.idCardFront"
                :max-count="1"
                :after-read="afterRead"
              />
            </div>
            <div class="upload-item">
              <div class="upload-label">身份证反面</div>
              <van-uploader
                v-model="form.idCardBack"
                :max-count="1"
                :after-read="afterRead"
              />
            </div>
            <div class="upload-item" v-if="form.shopType === 'enterprise'">
              <div class="upload-label">营业执照</div>
              <van-uploader
                v-model="form.licenseImage"
                :max-count="1"
                :after-read="afterRead"
              />
            </div>
          </van-cell-group>
        </div>

        <div class="agreement">
          <van-checkbox v-model="agreed" shape="square">
            我已阅读并同意
            <span class="link" @click.stop="showAgreement = true">《商家入驻协议》</span>
          </van-checkbox>
        </div>

        <div class="submit-btn">
          <van-button block type="primary" native-type="submit" :disabled="!agreed" :loading="submitting">
            提交申请
          </van-button>
        </div>
      </van-form>
    </div>

    <!-- 协议弹窗 -->
    <van-popup v-model:show="showAgreement" position="bottom" round :style="{ height: '70%' }">
      <div class="agreement-content">
        <div class="agreement-title">商家入驻协议</div>
        <div class="agreement-body">
          <p>一、入驻条件</p>
          <p>1. 申请人须为具有完全民事行为能力的自然人或法人；</p>
          <p>2. 须提供真实有效的身份证明及经营资质；</p>
          <p>3. 须遵守平台各项规则和管理制度。</p>
          <p>二、权利与义务</p>
          <p>1. 商家有权在平台上发布和销售商品；</p>
          <p>2. 商家须保证商品质量和售后服务；</p>
          <p>3. 商家须按时处理订单和发货。</p>
          <p>三、费用说明</p>
          <p>平台根据经营类目收取相应佣金，具体费率以平台公告为准。</p>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { showToast } from 'vant'
import { applyMerchant, getApplyStatus } from '@/api/shop'

const applyInfo = ref<any>(null)
const showAgreement = ref(false)
const agreed = ref(false)
const submitting = ref(false)

const form = reactive({
  shopName: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  shopType: 'personal',
  companyName: '',
  businessLicense: '',
  businessScope: '',
  idCardFront: [],
  idCardBack: [],
  licenseImage: []
})

const statusConfig: Record<number, { icon: string; title: string; desc: string }> = {
  0: { icon: 'https://img.yzcdn.cn/vant/empty-image-default.png', title: '审核中', desc: '您的入驻申请正在审核中，请耐心等待' },
  1: { icon: 'https://img.yzcdn.cn/vant/empty-image-default.png', title: '审核通过', desc: '恭喜您已成功入驻，请前往商家中心管理店铺' },
  2: { icon: 'https://img.yzcdn.cn/vant/empty-image-default.png', title: '审核未通过', desc: '很抱歉，您的入驻申请未通过审核' }
}

const afterRead = (file: any) => {
  file.status = 'done'
  file.message = ''
}

const fetchApplyStatus = async () => {
  try {
    const res: any = await getApplyStatus()
    if (res.data) {
      applyInfo.value = res.data
    }
  } catch {
    // 静默失败
  }
}

const handleSubmit = async () => {
  if (!agreed.value) {
    showToast('请同意入驻协议')
    return
  }

  submitting.value = true
  try {
    await applyMerchant({
      shopName: form.shopName,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      contactEmail: form.contactEmail,
      shopType: form.shopType,
      companyName: form.companyName,
      businessLicense: form.businessLicense,
      businessScope: form.businessScope
    })
    showToast('申请已提交')
    fetchApplyStatus()
  } catch {
    // 静默失败
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchApplyStatus()
})
</script>

<style lang="scss" scoped>
.merchant-apply {
  min-height: 100vh;
  background: #f5f5f5;
}

.apply-status {
  padding: 20px 0;

  .status-detail {
    margin-top: 16px;
  }
}

.apply-form {
  .form-title {
    padding: 16px;
    font-size: 16px;
    font-weight: bold;
    background: #fff;
  }
}

.upload-section {
  margin-top: 12px;

  .section-title {
    padding: 0 16px 8px;
    font-size: 14px;
    font-weight: bold;
  }

  .upload-item {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    gap: 12px;

    .upload-label {
      font-size: 14px;
      color: #333;
      width: 80px;
      flex-shrink: 0;
    }
  }
}

.agreement {
  padding: 16px;

  .link {
    color: #1989fa;
  }
}

.submit-btn {
  padding: 0 16px 24px;
}

.agreement-content {
  padding: 20px;

  .agreement-title {
    font-size: 18px;
    font-weight: bold;
    text-align: center;
    margin-bottom: 16px;
  }

  .agreement-body {
    font-size: 14px;
    line-height: 1.8;
    color: #666;

    p {
      margin-bottom: 8px;
    }
  }
}
</style>
