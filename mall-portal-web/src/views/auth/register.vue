<template>
  <div class="register-page">
    <van-nav-bar title="注册" left-arrow @click-left="$router.back()" />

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
            v-model="form.password"
            type="password"
            name="password"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
          <van-field
            v-model="form.confirmPassword"
            type="password"
            name="confirmPassword"
            label="确认密码"
            placeholder="请再次输入密码"
            :rules="[{ validator: validatorConfirm, message: '两次密码不一致' }]"
          />
        </van-cell-group>

        <div class="btn-container">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            注册
          </van-button>
          <div class="login-link">
            已有账号？<span @click="$router.push('/login')">立即登录</span>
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
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  phone: '',
  password: '',
  confirmPassword: ''
})

const validatorConfirm = (val: string) => val === form.password

const onSubmit = async () => {
  loading.value = true
  try {
    await userStore.register(form.phone, form.password)
    showToast('注册成功')
    router.push('/login')
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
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
