<!--
  商品管理列表页：表格 + 上下架 + 编辑 + 删除
-->
<template>
  <div class="app-container">
    <!-- 筛选栏 -->
    <div class="filter-container">
      <el-input
        v-model="query.keyword"
        placeholder="商品名称"
        clearable
        style="width: 220px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="query.category" placeholder="商品分类" clearable style="width: 140px">
        <el-option
          v-for="(label, value) in CATEGORY_TEXT"
          :key="value"
          :label="label"
          :value="value"
        />
      </el-select>
      <el-select v-model="query.status" placeholder="上下架" clearable style="width: 120px">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button type="primary" :icon="Plus" @click="goCreate">发布商品</el-button>
    </div>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              style="width: 50px; height: 50px"
              fit="cover"
            />
            <span v-else class="text-secondary">无图</span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="name" min-width="180" show-overflow-tooltip />
        <el-table-column label="分类" width="100">
          <template #default="{ row }">{{ categoryIdText(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column label="价格" width="120" align="right">
          <template #default="{ row }">¥{{ formatPrice(row.basePrice) }}</template>
        </el-table-column>
        <el-table-column label="库存" prop="totalStock" width="100" align="center" />
        <el-table-column label="限购" width="90" align="center">
          <template #default="{ row }">{{ row.purchaseLimit || '不限' }}</template>
        </el-table-column>
        <el-table-column label="配送" width="130" align="center">
          <template #default="{ row }">
            {{
              row.supportExpress === 0 && row.supportPickup === 0
                ? '不支持'
                : row.supportExpress === 0
                  ? '仅自提'
                  : row.supportPickup === 0
                    ? '仅快递'
                    : '快递/自提'
            }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ PRODUCT_STATUS_TEXT[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button size="small" @click="goEdit(row.id)">编辑</el-button>
              <el-button
                size="small"
                :type="row.status === 1 ? 'warning' : 'success'"
                @click="handleToggleStatus(row as Product)"
                >{{ row.status === 1 ? '下架' : '上架' }}</el-button
              >
              <el-button size="small" type="danger" @click="handleDelete(row as Product)"
                >删除</el-button
              >
            </div>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        v-model:page="query.page"
        v-model:size="query.size"
        :total="total"
        @change="loadData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onActivated, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getProductList,
  updateProductStatus,
  deleteProduct,
  ProductStatus,
  type Product,
  type ProductQuery
} from '@/api/product'
import { formatPrice, PRODUCT_STATUS_TEXT } from '@/utils/format'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()
const loading = ref(false)
const tableData = ref<Product[]>([])
const total = ref(0)

/** 分类ID与文案的映射 */
const CATEGORY_ID_TEXT: Record<number, string> = {
  1: '单卡',
  2: '配件',
  3: '补充包',
  4: '其他'
}
const CATEGORY_TEXT: Record<string, string> = {
  card: '单卡',
  accessory: '配件',
  booster: '补充包',
  other: '其他'
}

function categoryIdText(categoryId?: number): string {
  return categoryId ? CATEGORY_ID_TEXT[categoryId] || '其他' : '其他'
}

const query = reactive<ProductQuery>({
  page: 1,
  size: 10,
  keyword: '',
  category: undefined,
  status: undefined
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await getProductList(query)
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.page = 1
  loadData()
}

function handleReset(): void {
  query.keyword = ''
  query.category = undefined
  query.status = undefined
  handleSearch()
}

function goCreate(): void {
  router.push('/product/create')
}

function goEdit(id: string): void {
  router.push(`/product/edit/${id}`)
}

// 上下架切换
async function handleToggleStatus(row: Product): Promise<void> {
  const next = row.status === 1 ? ProductStatus.OFF_SHELF : ProductStatus.ON_SHELF
  await updateProductStatus(row.id, next)
  ElMessage.success(next === 1 ? '已上架' : '已下架')
  loadData()
}

// 删除商品
async function handleDelete(row: Product): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除商品「${row.name}」吗？`, '提示', { type: 'warning' })
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 取消
  }
}

onMounted(loadData)

// keep-alive组件被激活时重新加载数据
onActivated(loadData)
</script>

<style scoped lang="scss">
.text-secondary {
  color: $color-text-secondary;
  font-size: 12px;
}
</style>
