<template>
  <div class="order-page">
    <el-card shadow="never">
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 160px" @change="handleSearch">
          <el-option label="待支付" value="UNPAID" />
          <el-option label="已支付" value="PAID" />
          <el-option label="已取消" value="CANCELLED" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
        <el-button type="primary" :icon="Refresh" @click="fetchData">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%; margin-top: 16px">
        <el-table-column prop="orderNo" label="订单号" min-width="200" />
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="商品明细" min-width="260">
          <template #default="{ row }">
            <div v-for="item in row.items" :key="item.productId" class="order-item">
              {{ item.productName }} × {{ item.quantity }}（¥{{ item.price }}）
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'UNPAID'" type="success" link @click="handlePay(row)">支付</el-button>
            <el-button v-if="row.status === 'UNPAID'" type="danger" link @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderPage, cancelOrder, payOrder } from '@/api/order'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ status: '', pageNum: 1, pageSize: 10 })

const statusMap = {
  UNPAID: { label: '待支付', type: 'warning' },
  PAID: { label: '已支付', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' },
  COMPLETED: { label: '已完成', type: '' }
}

function statusLabel(status) {
  return statusMap[status]?.label || status
}

function statusType(status) {
  return statusMap[status]?.type || ''
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.status) delete params.status
    const res = await getOrderPage(params)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchData()
}

async function handlePay(row) {
  await ElMessageBox.confirm(`确认支付订单 ${row.orderNo}？金额 ¥${row.totalAmount}`, '模拟支付', { type: 'info' })
  await payOrder(row.id)
  ElMessage.success('支付成功')
  fetchData()
}

async function handleCancel(row) {
  await ElMessageBox.confirm(`确定取消订单 ${row.orderNo}？`, '提示', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('订单已取消')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.order-item {
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
}
</style>
