<template>
  <div class="login-page">
    <van-nav-bar title="登录" left-arrow @click-left="$router.back()" />

    <div class="form-container">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.username"
            name="username"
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
            v-model="form.captchaCode"
            name="captchaCode"
            label="验证码"
            placeholder="请输入验证码"
            :rules="[{ required: true, message: '请输入验证码' }]"
          >
            <template #button>
              <div class="captcha-box" @click="refreshCaptcha">
                <img v-if="captchaImg" :src="captchaImg" class="captcha-img" />
                <span v-else class="captcha-loading">获取中...</span>
              </div>
            </template>
          </van-field>
        </van-cell-group>

        <div class="btn-container">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            登录
          </van-button>
          <div class="link-row">
            <span class="forgot-link" @click="$router.push('/forgot')">忘记密码？</span>
            <span class="register-link" @click="$router.push('/register')">还没有账号？立即注册</span>
          </div>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import { getCaptcha } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaImg = ref('')
const captchaId = ref('')

const form = reactive({
  username: '',
  password: '',
  captchaCode: ''
})

const refreshCaptcha = async () => {
  try {
    const res: any = await getCaptcha()
    captchaImg.value = `data:image/png;base64,${res.data.image}`
    captchaId.value = res.data.captchaId
  } catch {
    // 静默失败
  }
}

const onSubmit = async () => {
  loading.value = true
  try {
    await userStore.login(form.username, form.password, captchaId.value, form.captchaCode)
    showToast('登录成功')
    router.back()
  } catch (error) {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  refreshCaptcha()
})
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: #fff;
}

.form-container {
  padding: 20px;
}

.btn-container {
  margin-top: 20px;
  padding: 0 16px;

  .link-row {
    display: flex;
    justify-content: space-between;
    margin-top: 16px;
    font-size: 14px;
    color: #999;

    .forgot-link {
      color: #409eff;
    }

    .register-link {
      color: #409eff;
    }
  }
}

.captcha-box {
  width: 120px;
  height: 32px;
  border: 1px solid #ddd;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;

  .captcha-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .captcha-loading {
    font-size: 12px;
    color: #999;
  }
}
</style>
