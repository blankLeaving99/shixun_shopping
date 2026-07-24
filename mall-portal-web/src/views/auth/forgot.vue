<template>
  <div class="forgot-page">
    <van-nav-bar title="忘记密码" left-arrow @click-left="$router.back()" />

    <div class="form-container">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.phone"
            name="phone"
            label="手机号"
            placeholder="请输入手机号"
            :rules="[{ required: true, message: '请输入手机号' }]"
          />
          <van-field
            v-model="form.code"
            name="code"
            label="验证码"
            placeholder="请输入验证码"
            :rules="[{ required: true, message: '请输入验证码' }]"
          >
            <template #button>
              <van-button
                size="small"
                type="primary"
                :disabled="countdown > 0"
                @click="sendCode"
              >
                {{ countdown > 0 ? `${countdown}s` : '发送验证码' }}
              </van-button>
            </template>
          </van-field>
          <van-field
            v-model="form.newPassword"
            type="password"
            name="newPassword"
            label="新密码"
            placeholder="请输入新密码"
            :rules="[{ required: true, message: '请输入新密码' }]"
          />
          <van-field
            v-model="form.confirmPassword"
            type="password"
            name="confirmPassword"
            label="确认密码"
            placeholder="请再次输入新密码"
            :rules="[{ validator: validatorConfirm, message: '两次密码不一致' }]"
          />
        </van-cell-group>

        <div class="btn-container">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            重置密码
          </van-button>
          <div class="login-link">
            <span @click="$router.push('/login')">返回登录</span>
          </div>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { resetPassword, sendSms } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const countdown = ref(0)

const form = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const validatorConfirm = (val: string) => val === form.newPassword

const sendCode = async () => {
  if (!form.phone || form.phone.length !== 11) {
    showToast('请输入正确的手机号')
    return
  }
  try {
    await sendSms({ phone: form.phone, type: 'reset' })
    showToast('验证码已发送')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch {
    // 错误由拦截器处理
  }
}

const onSubmit = async () => {
  loading.value = true
  try {
    await resetPassword({
      phone: form.phone,
      code: form.code,
      newPassword: form.newPassword
    })
    showToast('密码重置成功，请重新登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.forgot-page {
  min-height: 100vh;
  background: #fff;
}

.form-container {
  padding: 20px;
}

.btn-container {
  margin-top: 20px;
  padding: 0 16px;

  .login-link {
    text-align: center;
    margin-top: 16px;
    font-size: 14px;
    color: #999;

    span {
      color: #409eff;
    }
  }
}
</style>
