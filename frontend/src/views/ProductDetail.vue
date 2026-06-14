<template>
  <div class="product-detail-page">
    <el-card shadow="never">
      <div class="detail-header">
        <div class="image-box">
          <img :src="product.imageUrl || placeholder" alt="商品图片" />
        </div>
        <div class="info-box">
          <h2>{{ product.name }}</h2>
          <div class="price">¥{{ product.price.toFixed(2) }}</div>
          <promotion-tag
            v-if="promotionInfo.label"
            :label="promotionInfo.label"
            :type="promotionInfo.type"
            :description="promotionInfo.description"
          />
          <countdown-timer v-if="promotionInfo.endTime" :end-time="promotionInfo.endTime" />
          <div class="meta">
            <div>库存：{{ product.stock }}</div>
            <div>分类ID：{{ product.categoryId }}</div>
          </div>
        </div>
      </div>

      <div class="detail-body">
        <h3>商品描述</h3>
        <p>{{ product.description }}</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductById } from '@/api/product'
import PromotionTag from '@/components/PromotionTag.vue'
import CountdownTimer from '@/components/CountdownTimer.vue'

const route = useRoute()
const router = useRouter()
const placeholder = 'https://via.placeholder.com/360x240?text=商品图片'

const product = reactive({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  categoryId: null,
  description: '',
  imageUrl: ''
})

const promotionInfo = reactive({
  label: '',
  type: 'success',
  description: '',
  endTime: ''
})

async function loadProduct() {
  const id = route.params.id
  if (!id) {
    ElMessage.warning('未找到商品 ID')
    router.push('/products')
    return
  }
  try {
    const res = await getProductById(id)
    Object.assign(product, res.data)
    const end = new Date(Date.now() + 1000 * 60 * 60 * 4)
    promotionInfo.label = '限时促销'
    promotionInfo.type = product.price > 100 ? 'danger' : 'warning'
    promotionInfo.description = `满 100 元立减 20 元，活动截止 ${end.toLocaleString()}`
    promotionInfo.endTime = end.toISOString()
  } catch (error) {
    ElMessage.error('加载商品详情失败')
    router.push('/products')
  }
}

onMounted(loadProduct)
</script>

<style scoped>
.product-detail-page {
  padding: 24px;
}

.detail-header {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.image-box {
  width: 360px;
  max-width: 100%;
}

.image-box img {
  width: 100%;
  border-radius: 8px;
  object-fit: cover;
}

.info-box {
  flex: 1;
  min-width: 260px;
}

.info-box h2 {
  margin: 0;
  font-size: 28px;
}

.price {
  margin: 16px 0;
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
}

.meta {
  display: flex;
  gap: 24px;
  margin-top: 20px;
  color: #606266;
}

.detail-body {
  margin-top: 34px;
}

.detail-body h3 {
  margin-bottom: 12px;
}

.detail-body p {
  white-space: pre-wrap;
  line-height: 1.8;
  color: #424242;
}
</style>
