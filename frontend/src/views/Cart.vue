<template>
  <div class="cart-page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的购物车</span>
          <el-button type="primary" :disabled="!cartItems.length" :loading="orderLoading" @click="handleCheckout">
            结算下单
          </el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="cartItems" stripe border empty-text="购物车是空的，去挑选商品吧">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image :src="row.imageUrl" fit="cover" class="product-img">
                <template #error>
                  <div class="img-placeholder"><el-icon><Picture /></el-icon></div>
                </template>
              </el-image>
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="120">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.quantity"
              :min="1"
              :max="999"
              size="small"
              @change="val => handleQuantityChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计" width="120">
          <template #default="{ row }">
            <span class="subtotal">¥{{ row.subtotal }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleRemove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="cartItems.length" class="cart-footer">
        <span>共 {{ cartItems.length }} 件商品，合计：</span>
        <span class="total-amount">¥{{ totalAmount }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCartQuantity, removeFromCart } from '@/api/cart'
import { createOrder } from '@/api/order'

const router = useRouter()
const loading = ref(false)
const orderLoading = ref(false)
const cartItems = ref([])

const totalAmount = computed(() =>
  cartItems.value.reduce((sum, item) => sum + Number(item.subtotal), 0).toFixed(2)
)

async function fetchCart() {
  loading.value = true
  try {
    const res = await getCartList()
    cartItems.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleQuantityChange(row, val) {
  if (!val || val < 1) return
  await updateCartQuantity(row.productId, val)
  row.subtotal = (row.price * val).toFixed(2)
}

async function handleRemove(row) {
  await ElMessageBox.confirm(`确定移除「${row.productName}」吗？`, '提示', { type: 'warning' })
  await removeFromCart(row.productId)
  ElMessage.success('已移除')
  fetchCart()
}

async function handleCheckout() {
  await ElMessageBox.confirm(`确认下单？合计 ¥${totalAmount.value}`, '结算确认', { type: 'info' })
  orderLoading.value = true
  try {
    const res = await createOrder()
    ElMessage.success(`下单成功，订单号：${res.data.orderNo}`)
    router.push('/orders')
  } finally {
    orderLoading.value = false
  }
}

onMounted(fetchCart)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-img {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
}

.img-placeholder {
  width: 60px;
  height: 60px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.subtotal {
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  margin-top: 20px;
  text-align: right;
  font-size: 16px;
}

.total-amount {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
  margin-left: 8px;
}
</style>
