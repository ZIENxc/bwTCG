<!--
  活动管理列表页：表格展示 + 状态筛选 + 创建/编辑/取消/删除 + 开奖/查看中奖名单
-->
<template>
  <div class="app-container">
    <!-- 筛选栏 -->
    <div class="filter-container">
      <el-input
        v-model="query.keyword"
        placeholder="活动名称"
        clearable
        style="width: 220px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="query.status" placeholder="活动状态" clearable style="width: 140px">
        <el-option
          v-for="(label, value) in ACTIVITY_STATUS_TEXT"
          :key="value"
          :label="label"
          :value="Number(value)"
        />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button type="primary" :icon="Plus" @click="goCreate">创建活动</el-button>
    </div>

    <!-- 活动表格 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="活动名称" prop="title" min-width="180" show-overflow-tooltip />
        <el-table-column label="类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 2 ? 'danger' : 'primary'" size="small">
              {{ typeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="340">
          <template #default="{ row }">
            <!-- 抽奖活动：显示报名时间 + 开奖时间 -->
            <template v-if="row.type === 2">
              <div>报名: {{ formatDateTime(row.enrollStartTime) }}</div>
              <div class="text-secondary">至 {{ formatDateTime(row.enrollEndTime) }}</div>
              <div v-if="row.drawTime" class="text-secondary">
                开奖: {{ formatDateTime(row.drawTime) }}
              </div>
              <div v-else class="text-secondary">开奖时间未设置</div>
            </template>
            <!-- 赛事活动：显示活动时间 -->
            <template v-else>
              <div>{{ formatDateTime(row.activityStartTime) }}</div>
              <div class="text-secondary">至 {{ formatDateTime(row.activityEndTime) }}</div>
            </template>
          </template>
        </el-table-column>
        <el-table-column label="报名人数" width="120" align="center">
          <template #default="{ row }">
            {{ row.currentParticipants
            }}<span v-if="row.maxParticipants"> / {{ row.maxParticipants }}</span>
          </template>
        </el-table-column>
        <el-table-column label="抽奖场次" width="110" align="center">
          <template #default="{ row }">
            <span v-if="row.requiredMatchCount > 0">{{ row.requiredMatchCount }} 场</span>
            <span v-else class="text-secondary">不限</span>
          </template>
        </el-table-column>
        <el-table-column label="抽奖状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.lotteryDrawn === 1" type="success">已开奖</el-tag>
            <el-tag v-else type="warning">未开奖</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="ACTIVITY_STATUS_TYPE[row.status] as any">
              {{ getStatusText(ACTIVITY_STATUS_TEXT, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="380" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button size="small" @click="goEdit(row.id)">编辑</el-button>
              <el-button
                v-if="row.type === ACTIVITY_TYPE.LOTTERY && row.lotteryDrawn !== 1"
                size="small"
                type="primary"
                @click="handleConfigurePrizes(row as Activity)"
                >配置奖品</el-button
              >
              <el-button
                v-if="row.type === ACTIVITY_TYPE.LOTTERY && row.lotteryDrawn === 1"
                size="small"
                type="success"
                @click="handleViewWinners(row as Activity)"
                >中奖名单</el-button
              >
              <el-button
                v-else-if="row.type === ACTIVITY_TYPE.LOTTERY"
                size="small"
                type="warning"
                @click="handleOpenLottery(row as Activity)"
                >开奖</el-button
              >
              <el-button
                v-if="
                  row.status === ActivityStatus.ENROLLING || row.status === ActivityStatus.ONGOING
                "
                size="small"
                @click="handleCancel(row as Activity)"
                >取消</el-button
              >
              <el-button
                size="small"
                type="danger"
                :disabled="row.status === ActivityStatus.ONGOING"
                @click="handleDelete(row as Activity)"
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

    <!-- 活动奖品配置弹窗 -->
    <el-dialog
      v-model="prizeDialogVisible"
      :title="`配置奖品 - ${currentActivity?.title || ''}`"
      width="760px"
      :close-on-click-modal="false"
    >
      <el-alert
        title="每位参与者按中奖概率依次抽取一个奖品；全部奖品的概率总和不能超过 100%。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />
      <el-table v-loading="prizeLoading" :data="availablePrizes" border max-height="420">
        <el-table-column label="选择" width="70" align="center">
          <template #default="{ row }">
            <el-checkbox
              :model-value="configuredPrizeIds.includes(String(row.id))"
              @change="togglePrize(String(row.id), $event)"
            >
              <span class="sr-only">选择 {{ row.name }}</span>
            </el-checkbox>
          </template>
        </el-table-column>
        <el-table-column label="奖品名称" prop="name" min-width="160" />
        <el-table-column label="等级" width="100" align="center">
          <template #default="{ row }">{{ PRIZE_LEVEL_MAP[row.level] || '未知' }}</template>
        </el-table-column>
        <el-table-column label="库存" prop="stock" width="80" align="center" />
        <el-table-column label="中奖概率" width="110" align="center">
          <template #default="{ row }">{{ formatWinRate(row.winRate) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="probability-summary">
        已选 {{ configuredPrizeIds.length }} 项，概率合计
        <strong :class="{ 'text-danger': selectedProbability > 1 }">
          {{ (selectedProbability * 100).toFixed(2) }}%
        </strong>
      </div>
      <template #footer>
        <el-button @click="prizeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="prizeSaving" @click="savePrizeConfiguration">
          保存配置
        </el-button>
      </template>
    </el-dialog>

    <!-- 开奖结果弹窗 -->
    <el-dialog
      v-model="lotteryDialogVisible"
      title="开奖结果"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="lotteryResult.length > 0">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="中奖人数"
            >{{ lotteryResult.length }} 人</el-descriptions-item
          >
          <el-descriptions-item label="开奖时间">{{
            formatDateTime(Date.now())
          }}</el-descriptions-item>
        </el-descriptions>

        <el-table :data="lotteryResult" border stripe style="margin-top: 16px">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column label="中奖用户" prop="username" min-width="120" />
          <el-table-column label="中奖奖品" prop="prizeName" min-width="150" />
          <el-table-column label="等级" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.prizeLevelDesc" size="small">{{ row.prizeLevelDesc }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-empty v-else description="暂无中奖记录" />

      <template #footer>
        <el-button @click="lotteryDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 中奖名单弹窗 -->
    <el-dialog v-model="winnersDialogVisible" title="中奖名单" width="700px">
      <div v-loading="winnersLoading">
        <el-empty v-if="!winnersLoading && winnersList.length === 0" description="暂无中奖记录" />

        <el-table v-else :data="winnersList" border stripe>
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column label="中奖用户" prop="username" min-width="120" />
          <el-table-column label="中奖奖品" prop="prizeName" min-width="150" />
          <el-table-column label="等级" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.prizeLevelDesc" size="small">{{ row.prizeLevelDesc }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="中奖时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.winTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <template #footer>
        <el-button @click="winnersDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onActivated, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElLoading, ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getActivityList,
  cancelActivity,
  deleteActivity,
  openLottery,
  getWinners,
  countRegistrations,
  ActivityStatus,
  ACTIVITY_TYPE,
  ACTIVITY_TYPE_TEXT,
  type Activity,
  type ActivityQuery,
  type WinnerVO
} from '@/api/activity'
import {
  formatDateTime,
  getStatusText,
  ACTIVITY_STATUS_TEXT,
  ACTIVITY_STATUS_TYPE
} from '@/utils/format'
import Pagination from '@/components/Pagination.vue'
import {
  configActivityPrizes,
  getConfiguredPrizes,
  listPrize,
  PRIZE_LEVEL_MAP,
  type Prize
} from '@/api/activity/prize'

const router = useRouter()
const loading = ref(false)
const tableData = ref<Activity[]>([])
const total = ref(0)

// 活动奖品配置
const prizeDialogVisible = ref(false)
const prizeLoading = ref(false)
const prizeSaving = ref(false)
const currentActivity = ref<Activity | null>(null)
const availablePrizes = ref<Prize[]>([])
const configuredPrizeIds = ref<string[]>([])
const selectedProbability = computed(() => {
  const selectedIds = new Set(configuredPrizeIds.value)
  return availablePrizes.value
    .filter((prize) => prize.id && selectedIds.has(String(prize.id)))
    .reduce((sum, prize) => sum + Number(prize.winRate || 0), 0)
})

// 开奖相关
const lotteryDialogVisible = ref(false)
const lotteryResult = ref<WinnerVO[]>([])

// 中奖名单相关
const winnersDialogVisible = ref(false)
const winnersLoading = ref(false)
const winnersList = ref<WinnerVO[]>([])

// 查询参数
const query = reactive<ActivityQuery & { page: number; size: number }>({
  page: 1,
  size: 10,
  keyword: '',
  status: undefined
})

// 活动类型文案
function typeText(type: number): string {
  return ACTIVITY_TYPE_TEXT[type] || '未知'
}

// 查询活动列表
async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await getActivityList(query)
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
  query.status = undefined
  handleSearch()
}

function goCreate(): void {
  router.push('/activity/create')
}

function goEdit(id: string): void {
  router.push(`/activity/edit/${id}`)
}

function formatWinRate(winRate?: number): string {
  return `${(Number(winRate || 0) * 100).toFixed(2)}%`
}

function togglePrize(prizeId: string, checked: unknown): void {
  if (checked) {
    if (!configuredPrizeIds.value.includes(prizeId)) {
      configuredPrizeIds.value.push(prizeId)
    }
  } else {
    configuredPrizeIds.value = configuredPrizeIds.value.filter((id) => id !== prizeId)
  }
}

async function handleConfigurePrizes(row: Activity): Promise<void> {
  currentActivity.value = row
  prizeDialogVisible.value = true
  prizeLoading.value = true
  try {
    const [prizePage, configuredIds] = await Promise.all([
      listPrize({ page: 1, size: 1000 }),
      getConfiguredPrizes(row.id)
    ])
    availablePrizes.value = prizePage.records || []
    configuredPrizeIds.value = (configuredIds || []).map(String)
  } finally {
    prizeLoading.value = false
  }
}

async function savePrizeConfiguration(): Promise<void> {
  if (!currentActivity.value) return
  if (selectedProbability.value > 1.000001) {
    ElMessage.warning('所选奖品中奖概率总和不能超过 100%')
    return
  }
  const selectedIds = new Set(configuredPrizeIds.value)
  const unavailable = availablePrizes.value.filter(
    (prize) =>
      prize.id && selectedIds.has(String(prize.id)) && (prize.status !== 1 || prize.stock <= 0)
  )
  if (unavailable.length > 0) {
    ElMessage.warning(
      `请取消选择已禁用或无库存的奖品：${unavailable.map((item) => item.name).join('、')}`
    )
    return
  }
  prizeSaving.value = true
  try {
    await configActivityPrizes(currentActivity.value.id, configuredPrizeIds.value)
    ElMessage.success('活动奖品配置已保存')
    prizeDialogVisible.value = false
  } finally {
    prizeSaving.value = false
  }
}

// 取消活动
async function handleCancel(row: Activity): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定要取消活动「${row.title}」吗？`, '提示', {
      type: 'warning'
    })
    await cancelActivity(row.id)
    ElMessage.success('活动已取消')
    loadData()
  } catch {
    // 取消操作
  }
}

// 删除活动
async function handleDelete(row: Activity): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定要删除活动「${row.title}」吗？删除后不可恢复`, '提示', {
      type: 'warning'
    })
    await deleteActivity(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 取消操作
  }
}

// 开奖
async function handleOpenLottery(row: Activity): Promise<void> {
  try {
    const configuredIds = await getConfiguredPrizes(row.id)
    if (!configuredIds || configuredIds.length === 0) {
      ElMessage.warning('请先为该活动配置奖品')
      await handleConfigurePrizes(row)
      return
    }

    // 先查询报名人数
    const registerCount = await countRegistrations(row.id)

    if (registerCount === 0) {
      ElMessage.warning('暂无用户报名，无法开奖')
      return
    }

    await ElMessageBox.confirm(
      `确定要为活动「${row.title}」开奖吗？当前已有 ${registerCount} 人报名参与抽奖。`,
      '开奖确认',
      { type: 'warning' }
    )

    const loadingInstance = ElLoading.service({ text: '正在开奖...' })
    let result: WinnerVO[]
    try {
      result = await openLottery(row.id)
    } finally {
      loadingInstance.close()
    }

    lotteryResult.value = result || []
    lotteryDialogVisible.value = true

    ElMessage.success(`开奖完成！共产生 ${result?.length || 0} 位中奖者`)

    // 刷新活动列表
    loadData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || '开奖失败')
    }
  }
}

// 查看中奖名单
async function handleViewWinners(row: Activity): Promise<void> {
  winnersLoading.value = true
  winnersDialogVisible.value = true

  try {
    const winners = await getWinners(row.id)
    winnersList.value = winners || []
  } catch (err: any) {
    ElMessage.error(err?.message || '获取中奖名单失败')
  } finally {
    winnersLoading.value = false
  }
}

onMounted(loadData)

// keep-alive组件被激活时重新加载数据（如从创建页返回）
onActivated(loadData)
</script>

<style scoped lang="scss">
.text-secondary {
  color: $color-text-secondary;
  font-size: 12px;
}

.table-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.probability-summary {
  margin-top: 12px;
  text-align: right;
  color: $color-text-secondary;
}

.text-danger {
  color: #f56c6c;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}
</style>
