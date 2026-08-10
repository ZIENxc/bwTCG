<!--
  兑换商品管理页：表格 + 新增/编辑弹窗 + 上下架 + 删除
-->
<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="query.keyword"
        placeholder="兑换商品名称"
        clearable
        style="width: 220px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增兑换商品</el-button>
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
        <el-table-column label="名称" prop="name" min-width="180" show-overflow-tooltip />
        <el-table-column label="所需积分" prop="pointsCost" width="120" align="center" />
        <el-table-column label="库存" prop="stock" width="100" align="center" />
        <el-table-column label="已兑换" prop="exchangedCount" width="100" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button size="small" @click="openDialog(row as ExchangeProduct)">编辑</el-button>
              <el-button
                size="small"
                :type="row.status === 1 ? 'warning' : 'success'"
                @click="handleToggle(row as ExchangeProduct)"
              >{{ row.status === 1 ? '下架' : '上架' }}</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row as ExchangeProduct)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑兑换商品' : '新增兑换商品'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="商品名称" />
        </el-form-item>
        <el-form-item label="封面图">
          <Upload v-model="form.coverImage" :limit="1" />
        </el-form-item>
        <el-form-item label="所需积分" prop="pointsCost">
          <el-input-number v-model="form.pointsCost" :min="1" :controls="false" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :controls="false" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import {
  getExchangeList,
  createExchangeProduct,
  updateExchangeProduct,
  deleteExchangeProduct,
  toggleExchangeStatus,
  type ExchangeProduct,
  type ExchangeForm
} from '@/api/exchange'
import type { PageQuery } from '@/api/request'
import Pagination from '@/components/Pagination.vue'
import Upload from '@/components/Upload.vue'

const loading = ref(false)
const tableData = ref<ExchangeProduct[]>([])
const total = ref(0)
const query = reactive<PageQuery>({ page: 1, size: 10, keyword: '' })

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)
const isEdit = computed(() => editingId.value !== null)

const form = reactive<ExchangeForm>({
  name: '',
  coverImage: '',
  description: '',
  pointsCost: 0,
  stock: 0
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  pointsCost: [{ required: true, message: '请输入所需积分', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await getExchangeList(query)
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

function openDialog(row?: ExchangeProduct): void {
  editingId.value = row?.id ?? null
  form.name = row?.name || ''
  form.coverImage = row?.coverImage || ''
  form.description = row?.description || ''
  form.pointsCost = row?.pointsCost || 0
  form.stock = row?.stock || 0
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (isEdit.value) {
        await updateExchangeProduct(editingId.value!, { ...form })
        ElMessage.success('更新成功')
      } else {
        await createExchangeProduct({ ...form })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } finally {
      submitting.value = false
    }
  })
}

async function handleToggle(row: ExchangeProduct): Promise<void> {
  await toggleExchangeStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('操作成功')
  loadData()
}

async function handleDelete(row: ExchangeProduct): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
    await deleteExchangeProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.text-secondary {
  color: $color-text-secondary;
  font-size: 12px;
}
</style>
