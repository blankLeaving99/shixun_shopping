<template>
  <div class="product-card" @click="goDetail">
    <van-image
      :src="product.pic"
      fit="cover"
      class="product-img"
      @click.stop="previewImage"
    />
    <div class="product-info">
      <div class="product-name van-multi-ellipsis--l2">{{ product.name }}</div>
      <div class="product-price">
        <span class="price-symbol">¥</span>
        <span class="price-value">{{ product.price }}</span>
        <span v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</span>
      </div>
      <div class="product-sales" v-if="product.sales !== undefined">
        已售 {{ product.sales }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

interface Product {
  id: number
  name: string
  pic: string
  price: number
  originalPrice?: number
  sales?: number
}

const props = defineProps<{
  product: Product
}>()

const router = useRouter()

const goDetail = () => {
  router.push(`/product/${props.product.id}`)
}

const previewImage = () => {
  // handled by ImagePreview if needed
}
</script>

<style lang="scss" scoped>
.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .product-img {
    width: 100%;
    aspect-ratio: 1;
  }

  .product-info {
    padding: 8px 10px 10px;

    .product-name {
      font-size: 13px;
      line-height: 1.4;
      min-height: 36px;
    }

    .product-price {
      margin-top: 4px;

      .price-symbol {
        font-size: 11px;
        color: #ff4444;
      }

      .price-value {
        font-size: 18px;
        font-weight: bold;
        color: #ff4444;
      }

      .original-price {
        font-size: 12px;
        color: #999;
        text-decoration: line-through;
        margin-left: 4px;
      }
    }

    .product-sales {
      font-size: 11px;
      color: #999;
      margin-top: 2px;
    }
  }
}
</style>
