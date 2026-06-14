<template>
  <div class="product-page">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商品名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
        />
        <el-input-number v-model="query.categoryId" placeholder="分类ID" :min="0" controls-position="right" style="width: 140px" />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button type="success" :icon="Plus" @click="handleAdd">新增商品</el-button>
        <el-button type="warning" :icon="MagicStick" @click="showAiDialog = true">AI生成</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%; margin-top: 16px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="categoryId" label="分类ID" width="90" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleAddToCart(row)">加购</el-button>
            <el-button type="info" link @click="viewDetail(row)">查看</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分类ID" prop="categoryId">
          <el-input-number v-model="form.categoryId" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="form.imageUrl" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- AI生成弹窗 -->
    <el-dialog v-model="showAiDialog" title="AI商品生成" width="520px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="商品类型">
          <el-select v-model="aiType" placeholder="选择或输入类型" filterable allow-create style="width: 100%">
            <el-option label="手机" value="手机" />
            <el-option label="电脑" value="电脑" />
            <el-option label="服装" value="服装" />
            <el-option label="耳机" value="耳机" />
            <el-option label="鞋" value="鞋" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="aiResult" class="ai-result">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="商品名称">{{ aiResult.name }}</el-descriptions-item>
          <el-descriptions-item label="价格区间">¥{{ aiResult.minPrice }} - ¥{{ aiResult.maxPrice }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ aiResult.description }}</el-descriptions-item>
          <el-descriptions-item label="卖点">
            <el-tag v-for="(point, i) in aiResult.sellingPoints" :key="i" style="margin: 2px">{{ point }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showAiDialog = false">关闭</el-button>
        <el-button type="warning" :loading="aiLoading" @click="handleAiGenerate">生成</el-button>
        <el-button v-if="aiResult" type="primary" @click="applyAiResult">应用到表单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus, MagicStick } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductPage, createProduct, updateProduct, deleteProduct, aiGenerateProduct } from '@/api/product'
import { addToCart } from '@/api/cart'

const loading = ref(false)
const submitLoading = ref(false)
const aiLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const showAiDialog = ref(false)
const isEdit = ref(false)
const formRef = ref()
const aiType = ref('手机')
const aiResult = ref(null)

const query = reactive({ keyword: '', categoryId: null, pageNum: 1, pageSize: 10 })
const router = useRouter()

const defaultForm = () => ({
  id: null,
  name: '',
  price: 99.99,
  stock: 100,
  categoryId: 1,
  description: '',
  imageUrl: 'https://via.placeholder.com/200'
})

const form = reactive(defaultForm())

const formRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.keyword) delete params.keyword
    if (!params.categoryId) delete params.categoryId
    const res = await getProductPage(params)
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

function handleAdd() {
  isEdit.value = false
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateProduct(form)
      ElMessage.success('修改成功')
    } else {
      await createProduct(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除商品「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

async function handleAddToCart(row) {
  await addToCart({ productId: row.id, quantity: 1 })
  ElMessage.success('已加入购物车')
}

async function handleAiGenerate() {
  if (!aiType.value) {
    ElMessage.warning('请输入商品类型')
    return
  }
  aiLoading.value = true
  try {
    const res = await aiGenerateProduct({ categoryType: aiType.value })
    aiResult.value = res.data
  } finally {
    aiLoading.value = false
  }
}

function applyAiResult() {
  if (!aiResult.value) return
  isEdit.value = false
  Object.assign(form, {
    ...defaultForm(),
    name: aiResult.value.name,
    price: aiResult.value.minPrice,
    description: aiResult.value.description + '\n卖点：' + aiResult.value.sellingPoints.join('、')
  })
  showAiDialog.value = false
  dialogVisible.value = true
}

function viewDetail(row) {
  router.push({ name: 'ProductDetail', params: { id: row.id } })
}

onMounted(fetchData)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.ai-result {
  margin-top: 16px;
}
</style>
