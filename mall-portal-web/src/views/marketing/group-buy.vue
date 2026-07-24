<template>
  <div class="group-buy-page">
    <van-nav-bar title="拼团活动" left-arrow @click-left="$router.back()" />

    <div class="group-list" v-if="groupList.length">
      <div class="group-item" v-for="item in groupList" :key="item.id">
        <van-image :src="item.productImage" fit="cover" class="product-img" />
        <div class="group-info">
          <div class="product-name">{{ item.productName }}</div>
          <div class="group-price">
            <span class="price">¥{{ item.groupPrice }}</span>
            <span class="original">¥{{ item.originalPrice }}</span>
          </div>
          <div class="group-status">
            <span class="member-count">已拼 {{ item.groupCount }} 人</span>
            <van-button type="primary" size="small" round @click="handleJoinGroup(item)">
              立即拼团
            </van-button>
          </div>
        </div>
      </div>
    </div>

    <van-empty v-else description="暂无拼团活动" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()
const groupList = ref<any[]>([])

const fetchGroupList = async () => {
  try {
    const res: any = await request.get('/group/list')
    groupList.value = res.data || []
  } catch {
    // 静默失败
  }
}

const handleJoinGroup = async (item: any) => {
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  try {
    await request.post('/group/join', { groupId: item.id })
    showToast('已加入拼团')
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchGroupList()
})
</script>

<style lang="scss" scoped>
.group-buy-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.group-list {
  padding: 12px;

  .group-item {
    display: flex;
    background: #fff;
    border-radius: 8px;
    padding: 12px;
    margin-bottom: 12px;

    .product-img {
      width: 100px;
      height: 100px;
      border-radius: 4px;
    }

    .group-info {
      flex: 1;
      margin-left: 12px;
      display: flex;
      flex-direction: column;
      justify-content: space-between;

      .product-name {
        font-size: 14px;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .group-price {
        display: flex;
        align-items: baseline;
        gap: 8px;
        margin-top: 8px;

        .price {
          font-size: 18px;
          color: #f44336;
          font-weight: bold;
        }

        .original {
          font-size: 12px;
          color: #999;
          text-decoration: line-through;
        }
      }

      .group-status {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 8px;

        .member-count {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
}
</style>
