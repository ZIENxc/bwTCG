<!--
  奖品管理列表页
-->
<template>
  <div class="app-container">
    <!-- 筛选栏 -->
    <div class="filter-container">
      <el-input
        v-model="query.name"
        placeholder="奖品名称"
        clearable
        style="width: 220px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="query.level" placeholder="奖品等级" clearable style="width: 140px">
        <el-option
          v-for="(label, value) in PRIZE_LEVEL_MAP"
          :key="value"
          :label="label"
          :value="Number(value)"
        />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增奖品</el-button>
    </div>

    <!-- 奖品表格 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="奖品图片" width="100" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="row.image"
              style="width: 60px; height: 60px"
              fit="cover"
              :preview-src-list="[row.image]"
            />
            <div v-else class="no-image">无</div>
          </template>
        </el-table-column>
        <el-table-column label="奖品名称" prop="name" min-width="150" show-overflow-tooltip />
        <el-table-column label="等级" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.level" :type="levelTagType(row.level)" size="small">
              {{ PRIZE_LEVEL_MAP[row.level] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="库存" prop="stock" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.stock === 0 }">{{ row.stock ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="中奖概率" width="120" align="center">
          <template #default="{ row }">
            {{ row.winRate ? (row.winRate * 100).toFixed(2) + '%' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="() => handleStatusChange(row as Prize)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row as Prize)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row as Prize)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="奖品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入奖品名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="奖品图片">
          <el-upload
            class="avatar-uploader"
            action="/api/merchant/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :headers="uploadHeaders"
          >
            <img v-if="form.image" :src="form.image" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="奖品等级" prop="level">
              <el-select v-model="form.level" placeholder="请选择等级" style="width: 100%">
                <el-option
                  v-for="(label, value) in PRIZE_LEVEL_MAP"
                  :key="value"
                  :label="label"
                  :value="Number(value)"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序号">
              <el-input-number v-model="form.sortOrder" :min="0" :max="8" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存数量" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="中奖概率">
              <el-input-number
                v-model="form.winRate"
                :min="0"
                :max="1"
                :step="0.01"
                :precision="4"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="奖品描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入奖品描述"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  listPrize,
  getPrize,
  addPrize,
  updatePrize,
  delPrize,
  levelTagType,
  PRIZE_LEVEL_MAP,
  type Prize,
  type PrizeForm,
  type PrizeQuery
} from '@/api/activity/prize'
import Pagination from '@/components/Pagination.vue'
import { getToken } from '@/utils/auth'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<Prize[]>([])
const total = ref(0)

const dialogVisible = ref(false)
const formRef = ref()
const isEdit = ref(false)

const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + (getToken() || '')
}))

// 查询参数
const query = reactive<PrizeQuery>({
  page: 1,
  size: 10,
  name: '',
  level: undefined,
  status: undefined
})

// 表单数据
const form = reactive<PrizeForm>({
  id: undefined,
  name: '',
  image: '',
  description: '',
  stock: 100,
  winRate: 0.01,
  level: 3,
  sortOrder: 0,
  status: 1
})

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入奖品名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择奖品等级', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

const dialogTitle = computed(() => (isEdit.value ? '编辑奖品' : '新增奖品'))

// 查询奖品列表
async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await listPrize(query)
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
  query.name = ''
  query.level = undefined
  query.status = undefined
  query.page = 1
  loadData()
}

// 状态变更
async function handleStatusChange(row: Prize): Promise<void> {
  try {
    await updatePrize(row.id!, { status: row.status })
    ElMessage.success('状态更新成功')
  } catch {
    // 恢复状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// 上传成功
function handleUploadSuccess(res: any) {
  form.image = res?.data?.url || res?.url || res
}

// 上传前校验
function beforeUpload(file: File): boolean {
  const isImage = /image\/(jpeg|jpg|png|gif)/.test(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片格式文件!')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
  }
  return isImage && isLt2M
}

// 新增
function handleAdd(): void {
  isEdit.value = false
  Object.assign(form, {
    id: undefined,
    name: '',
    image: '',
    description: '',
    stock: 100,
    winRate: 0.01,
    level: 3,
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
async function handleEdit(row: Prize): Promise<void> {
  isEdit.value = true
  try {
    const detail = await getPrize(row.id!)
    Object.assign(form, {
      id: detail.id,
      name: detail.name,
      image: detail.image,
      description: detail.description,
      stock: detail.stock,
      winRate: detail.winRate,
      level: detail.level,
      sortOrder: detail.sortOrder ?? 0,
      status: detail.status
    })
    dialogVisible.value = true
  } catch {
    // 错误已由拦截器处理
  }
}

// 提交
async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    submitting.value = true
    // 创建干净的普通对象，避免 reactive 代理序列化问题
    const data = {
      name: form.name,
      image: form.image,
      description: form.description,
      stock: form.stock,
      winRate: form.winRate,
      level: form.level,
      sortOrder: form.sortOrder,
      status: form.status
    }
    if (isEdit.value && form.id) {
      await updatePrize(form.id, data)
      ElMessage.success('修改成功')
    } else {
      await addPrize(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch {
    // 校验失败或请求失败
  } finally {
    submitting.value = false
  }
}

// 删除
async function handleDelete(row: Prize): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定要删除奖品「${row.name}」吗？`, '提示', {
      type: 'warning'
    })
    await delPrize(row.id!)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 取消操作
  }
}

onMounted(loadData)
</script>

<style scoped>
.no-image {
  color: #c0c4cc;
  font-size: 12px;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar {
  width: 178px;
  height: 178px;
  object-fit: cover;
  display: block;
}

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>
