<!--
  订单管理页：表格 + 状态筛选 + 发货 + 退款审批
-->
<template>
  <div class="app-container">
    <!-- 筛选栏 -->
    <div class="filter-container">
      <el-input
        v-model="query.orderNo"
        placeholder="订单号"
        clearable
        style="width: 220px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 140px">
        <el-option
          v-for="(label, value) in ORDER_STATUS_TEXT"
          :key="value"
          :label="label"
          :value="Number(value)"
        />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="订单号" prop="orderNo" min-width="180" show-overflow-tooltip />
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <div v-for="(item, idx) in row.items" :key="idx" class="order-item">
              <span class="text-ellipsis">{{ item.productName }}</span>
              <span class="text-secondary">x{{ item.quantity }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="买家" prop="nickname" width="120" />
        <el-table-column label="实付金额" width="120" align="right">
          <template #default="{ row }">¥{{ formatPrice(row.actualAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="ORDER_STATUS_TYPE[row.status] as any">
              {{ getStatusText(ORDER_STATUS_TEXT, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button
                v-if="row.status === 2"
                size="small"
                type="primary"
                @click="openShipDialog(row as Order)"
              >
                发货
              </el-button>
              <el-button
                v-if="row.refundStatus === 1"
                size="small"
                type="success"
                @click="handleApproveRefund(row as Order)"
              >
                同意退款
              </el-button>
              <el-button
                v-if="row.refundStatus === 1"
                size="small"
                type="danger"
                @click="openRejectDialog(row as Order)"
              >
                拒绝退款
              </el-button>
              <el-button size="small" @click="openDetailDialog(row as Order)">详情</el-button>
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

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="订单发货" width="440px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="订单号">
          <span>{{ currentOrder?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="物流公司">
          <el-input v-model="shipForm.company" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleShip">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝退款弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝退款" width="440px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="handleRejectRefund"
          >确认拒绝</el-button
        >
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <el-descriptions v-if="currentOrder" :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ getStatusText(ORDER_STATUS_TEXT, currentOrder.status) }}
        </el-descriptions-item>
        <el-descriptions-item label="买家">{{ currentOrder.nickname }}</el-descriptions-item>
        <el-descriptions-item label="实付金额"
          >¥{{ formatPrice(currentOrder.actualAmount) }}</el-descriptions-item
        >
        <el-descriptions-item label="收件人">{{ currentOrder.receiver }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentOrder.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{
          currentOrder.addressText
        }}</el-descriptions-item>
        <el-descriptions-item label="物流单号" :span="2">{{
          currentOrder.trackingNo || '-'
        }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{
          currentOrder.remark || '-'
        }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  getOrderList,
  shipOrder,
  approveRefund,
  rejectRefund,
  type Order,
  type OrderQuery
} from '@/api/order'
import {
  formatDateTime,
  formatPrice,
  getStatusText,
  ORDER_STATUS_TEXT,
  ORDER_STATUS_TYPE
} from '@/utils/format'
import Pagination from '@/components/Pagination.vue'

const loading = ref(false)
const tableData = ref<Order[]>([])
const total = ref(0)
const submitting = ref(false)

const query = reactive<OrderQuery>({
  page: 1,
  size: 10,
  orderNo: '',
  status: undefined
})

// 弹窗状态
const shipDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentOrder = ref<Order | null>(null)

const shipForm = reactive({ company: '', trackingNo: '' })
const rejectForm = reactive({ reason: '' })

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await getOrderList(query)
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
  query.orderNo = ''
  query.status = undefined
  handleSearch()
}

function openShipDialog(row: Order): void {
  currentOrder.value = row
  shipForm.company = ''
  shipForm.trackingNo = ''
  shipDialogVisible.value = true
}

function openRejectDialog(row: Order): void {
  currentOrder.value = row
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

function openDetailDialog(row: Order): void {
  currentOrder.value = row
  detailDialogVisible.value = true
}

// 发货
async function handleShip(): Promise<void> {
  if (!shipForm.trackingNo) {
    ElMessage.warning('请输入物流单号')
    return
  }
  submitting.value = true
  try {
    await shipOrder(currentOrder.value!.id, {
      trackingNo: shipForm.trackingNo,
      company: shipForm.company
    })
    ElMessage.success('发货成功')
    shipDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

// 同意退款
async function handleApproveRefund(row: Order): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定同意订单「${row.orderNo}」的退款吗？`, '提示', {
      type: 'warning'
    })
    await approveRefund(row.id)
    ElMessage.success('已同意退款')
    loadData()
  } catch {
    // 取消
  }
}

// 拒绝退款
async function handleRejectRefund(): Promise<void> {
  if (!rejectForm.reason) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  submitting.value = true
  try {
    await rejectRefund(currentOrder.value!.id, rejectForm.reason)
    ElMessage.success('已拒绝退款')
    rejectDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.order-item {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  padding: 2px 0;
}

.text-secondary {
  color: $color-text-secondary;
  flex-shrink: 0;
}
</style>
