<template>
  <div class="user-page">
    <div class="user-header">
      <div class="user-info" v-if="userStore.isLoggedIn">
        <van-image round :src="userInfo?.avatar || '/default-avatar.png'" class="avatar" @click="handleAvatarClick" />
        <div class="info">
          <div class="nickname">{{ userInfo?.nickname || '用户' }}</div>
          <div class="level">会员等级: {{ userInfo?.level || 1 }}</div>
        </div>
        <van-icon name="edit" @click="showProfileEdit = true" />
      </div>
      <div class="user-info" v-else @click="$router.push('/login')">
        <van-image round src="/default-avatar.png" class="avatar" />
        <div class="info">
          <div class="nickname">点击登录</div>
        </div>
      </div>
    </div>

    <!-- 订单入口 -->
    <div class="order-entry">
      <div class="entry-header">
        <span>我的订单</span>
        <span class="more" @click="$router.push('/user/orders')">全部订单 ></span>
      </div>
      <div class="entry-grid">
        <div class="entry-item" @click="$router.push('/user/orders?status=0')">
          <van-icon name="wallet-o" />
          <span>待付款</span>
        </div>
        <div class="entry-item" @click="$router.push('/user/orders?status=1')">
          <van-icon name="logistics" />
          <span>待发货</span>
        </div>
        <div class="entry-item" @click="$router.push('/user/orders?status=2')">
          <van-icon name="comment-o" />
          <span>待收货</span>
        </div>
        <div class="entry-item" @click="$router.push('/user/orders?status=3')">
          <van-icon name="records" />
          <span>已完成</span>
        </div>
      </div>
    </div>

    <!-- 功能列表 -->
    <van-cell-group inset class="menu-group">
      <van-cell title="每日签到" is-link icon="sign" @click="$router.push('/user/signin')" />
      <van-cell title="消息中心" is-link icon="bell" @click="$router.push('/user/message')" />
      <van-cell title="收货地址" is-link icon="location-o" @click="$router.push('/user/address')" />
      <van-cell title="我的优惠券" is-link icon="coupon-o" @click="$router.push('/user/coupons')" />
      <van-cell title="领券中心" is-link icon="coupon-o" @click="$router.push('/user/coupon-claim')" />
      <van-cell title="我的积分" is-link icon="point-gift-o" @click="$router.push('/user/points')" />
      <van-cell title="我的售后" is-link icon="shield-o" @click="$router.push('/user/after-sale-list')" />
      <van-cell title="我的评价" is-link icon="comment-o" @click="$router.push('/user/reviews')" />
    </van-cell-group>

    <van-cell-group inset class="menu-group">
      <van-cell title="修改密码" is-link icon="lock" @click="showPasswordEdit = true" />
      <van-cell title="帮助中心" is-link icon="question-o" @click="$router.push('/article')" />
      <van-cell title="客服中心" is-link icon="service-o" @click="$router.push('/article')" />
      <van-cell title="意见反馈" is-link icon="comment-o" @click="$router.push('/article')" />
      <van-cell title="关于我们" is-link icon="info-o" @click="$router.push('/article')" />
      <van-cell title="实名认证" is-link icon="shield-o" @click="$router.push('/user/realname')" />
      <van-cell title="账号注销" is-link icon="delete-o" @click="$router.push('/user/cancel')" />
    </van-cell-group>

    <van-button v-if="userStore.isLoggedIn" type="danger" block class="logout-btn" @click="handleLogout">
      退出登录
    </van-button>

    <!-- 个人信息编辑弹窗 -->
    <van-popup v-model:show="showProfileEdit" position="bottom" round :style="{ maxHeight: '80%' }">
      <div class="edit-form">
        <div class="form-title">编辑个人信息</div>
        <van-form @submit="onProfileSubmit">
          <van-cell-group inset>
            <van-field v-model="profileForm.nickname" label="昵称" placeholder="请输入昵称" />
            <van-field v-model="profileForm.email" label="邮箱" placeholder="请输入邮箱" />
            <van-cell title="性别">
              <template #right-icon>
                <van-radio-group v-model="profileForm.gender" direction="horizontal">
                  <van-radio :name="0">未知</van-radio>
                  <van-radio :name="1">男</van-radio>
                  <van-radio :name="2">女</van-radio>
                </van-radio-group>
              </template>
            </van-cell>
            <van-field v-model="profileForm.birthday" label="生日" placeholder="请选择生日" is-link readonly
              @click="showDatePicker = true" />
          </van-cell-group>

          <div class="btn-group">
            <van-button block type="primary" native-type="submit">保存</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <!-- 日期选择器 -->
    <van-calendar v-model:show="showDatePicker" @confirm="onDateConfirm" />

    <!-- 修改密码弹窗 -->
    <van-popup v-model:show="showPasswordEdit" position="bottom" round :style="{ maxHeight: '80%' }">
      <div class="edit-form">
        <div class="form-title">修改密码</div>
        <van-form @submit="onPasswordSubmit">
          <van-cell-group inset>
            <van-field v-model="passwordForm.oldPassword" type="password" label="旧密码"
              placeholder="请输入旧密码" :rules="[{ required: true, message: '请输入旧密码' }]" />
            <van-field v-model="passwordForm.newPassword" type="password" label="新密码"
              placeholder="请输入新密码" :rules="[{ required: true, message: '请输入新密码' }]" />
            <van-field v-model="passwordForm.confirmPassword" type="password" label="确认密码"
              placeholder="请再次输入新密码"
              :rules="[{ validator: validatorConfirm, message: '两次密码不一致' }]" />
          </van-cell-group>

          <div class="btn-group">
            <van-button block type="primary" native-type="submit">确认修改</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.getUserInfo())

const showProfileEdit = ref(false)
const showPasswordEdit = ref(false)
const showDatePicker = ref(false)

const profileForm = reactive({
  nickname: '',
  email: '',
  gender: 0,
  birthday: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatorConfirm = (val: string) => val === passwordForm.newPassword

const handleAvatarClick = () => {
  // 头像上传功能
  showToast('头像上传功能开发中')
}

const onDateConfirm = (date: Date) => {
  profileForm.birthday = date.toISOString().split('T')[0]
  showDatePicker.value = false
}

const onProfileSubmit = async () => {
  await request.put('/user/info', profileForm)
  showToast('保存成功')
  showProfileEdit.value = false
  // 刷新用户信息
  userStore.getUserInfo()
}

const onPasswordSubmit = async () => {
  await request.put('/user/password', {
    oldPassword: passwordForm.oldPassword,
    newPassword: passwordForm.newPassword
  })
  showToast('修改成功，请重新登录')
  showPasswordEdit.value = false
  userStore.logout()
}

const handleLogout = () => {
  userStore.logout()
}

onMounted(() => {
  if (userInfo.value) {
    Object.assign(profileForm, {
      nickname: userInfo.value.nickname || '',
      email: userInfo.value.email || '',
      gender: userInfo.value.gender || 0,
      birthday: userInfo.value.birthday || ''
    })
  }
})
</script>

<style lang="scss" scoped>
.user-page {
  padding-bottom: 60px;
}

.user-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;

  .user-info {
    display: flex;
    align-items: center;
    color: #fff;

    .avatar {
      width: 60px;
      height: 60px;
      border: 2px solid rgba(255, 255, 255, 0.5);
    }

    .info {
      flex: 1;
      margin-left: 16px;

      .nickname {
        font-size: 18px;
        font-weight: bold;
      }

      .level {
        font-size: 12px;
        opacity: 0.8;
        margin-top: 4px;
      }
    }

    .van-icon {
      font-size: 20px;
    }
  }
}

.order-entry {
  margin: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;

  .entry-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;

    span:first-child {
      font-weight: bold;
    }

    .more {
      font-size: 12px;
      color: #999;
    }
  }

  .entry-grid {
    display: flex;
    justify-content: space-around;

    .entry-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;

      span {
        font-size: 12px;
        color: #666;
      }
    }
  }
}

.menu-group {
  margin: 12px;
}

.logout-btn {
  margin: 20px 12px;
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
