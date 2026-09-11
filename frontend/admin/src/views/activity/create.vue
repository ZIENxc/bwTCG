<!--
  创建/编辑活动表单
  赛事活动：报名时间 + 活动时间 + 地点
  抽奖活动：报名时间 + 开奖时间（单时间点）
-->
<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑活动' : '创建活动' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="currentRules"
        label-width="120px"
        style="max-width: 720px"
      >
        <el-form-item label="活动类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">赛事活动</el-radio>
            <el-radio :value="2">抽奖活动</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="活动名称" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入活动名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item v-if="form.type === 1" label="赛制" prop="format">
          <el-radio-group v-model="form.format">
            <el-radio :value="1">瑞士制</el-radio>
            <el-radio :value="2">淘汰赛</el-radio>
            <el-radio :value="3">混合赛制</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="活动封面">
          <Upload v-model="form.coverImage" :limit="1" tip="建议尺寸 750x400，不超过 5MB" />
        </el-form-item>

        <!-- 赛事活动：显示地点 -->
        <el-form-item v-if="form.type === 1" label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>

        <el-form-item v-if="form.type === 1" label="经纬度" prop="locationCoordinate">
          <div class="coordinate-row">
            <el-input-number
              v-model="form.latitude"
              :min="-90"
              :max="90"
              :precision="6"
              :controls="false"
              placeholder="纬度"
            />
            <el-input-number
              v-model="form.longitude"
              :min="-180"
              :max="180"
              :precision="6"
              :controls="false"
              placeholder="经度"
            />
          </div>
          <span class="form-tip">用于签到距离校验，请填写活动地点的准确坐标</span>
        </el-form-item>

        <!-- 报名时间（两种活动都需要） -->
        <el-form-item label="报名时间" prop="enrollRange">
          <el-date-picker
            v-model="form.enrollRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="报名开始"
            end-placeholder="报名结束"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 赛事活动：活动时间段 -->
        <el-form-item v-if="form.type === 1" label="活动时间" prop="activityRange">
          <el-date-picker
            v-model="form.activityRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="活动开始"
            end-placeholder="活动结束"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 抽奖活动：开奖时间（单个时间点） -->
        <el-form-item v-if="form.type === 2" label="开奖时间" prop="drawTime">
          <el-date-picker
            v-model="form.drawTime"
            type="datetime"
            placeholder="请选择开奖时间"
            style="width: 100%"
          />
          <div class="form-tip">到时间系统自动开奖，也可手动开奖</div>
        </el-form-item>

        <el-form-item label="人数上限">
          <el-input-number v-model="form.maxParticipants" :min="0" :max="9999" />
          <span class="form-tip">0 表示不限</span>
        </el-form-item>

        <el-form-item label="报名费用（元）" prop="feeYuan">
          <el-input-number v-model="form.feeYuan" :min="0" :precision="2" :controls="false" />
          <span class="form-tip">0 表示免费</span>
        </el-form-item>

        <el-form-item v-if="form.type === 1" label="签到积分" prop="checkInPoints">
          <el-input-number v-model="form.checkInPoints" :min="0" :max="100000" :precision="0" />
          <span class="form-tip">报名用户线下签到成功后获得，0 表示不奖励积分</span>
        </el-form-item>

        <el-form-item label="活动描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            placeholder="活动详情说明"
          />
        </el-form-item>

        <el-form-item v-if="form.type === 1" label="奖品信息">
          <el-input
            v-model="form.prizeInfo"
            type="textarea"
            :rows="3"
            placeholder="可选，填写活动奖励说明"
          />
        </el-form-item>

        <el-form-item v-if="form.type === 1" label="计入抽选次数">
          <el-switch v-model="form.countForLottery" />
          <span class="form-tip">关闭后，该活动不会计入用户参与奖品抽选所需的参赛次数</span>
        </el-form-item>

        <!-- 抽奖配置 -->
        <el-divider content-position="left">抽奖配置</el-divider>

        <el-form-item label="最低比赛场次">
          <el-input-number v-model="form.requiredMatchCount" :min="0" :max="999" />
          <span class="form-tip">用户需要完成的比赛场次才能参与抽奖，0 表示不限制</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  createActivity,
  updateActivity,
  getActivityDetail,
  ACTIVITY_TYPE,
  type ActivityForm
} from '@/api/activity'
import { yuanToFen } from '@/utils/format'
import Upload from '@/components/Upload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)
const isLottery = computed(() => form.type === ACTIVITY_TYPE.LOTTERY)

const HOUR_MS = 60 * 60 * 1000
const DAY_MS = 24 * HOUR_MS

function createDefaultSchedule() {
  const enrollStart = new Date()
  enrollStart.setSeconds(0, 0)
  const enrollEnd = new Date(enrollStart.getTime() + 7 * DAY_MS)
  const activityStart = new Date(enrollEnd.getTime() + HOUR_MS)
  const activityEnd = new Date(activityStart.getTime() + 3 * HOUR_MS)
  return {
    enrollRange: [enrollStart, enrollEnd] as [Date, Date],
    activityRange: [activityStart, activityEnd] as [Date, Date],
    drawTime: new Date(activityStart)
  }
}

const defaultSchedule = createDefaultSchedule()

// 表单数据
const form = reactive<{
  type: number
  title: string
  coverImage: string
  format: number
  location: string
  latitude: number
  longitude: number
  enrollRange: [Date, Date] | null
  activityRange: [Date, Date] | null
  drawTime: Date | null
  maxParticipants: number
  feeYuan: number
  checkInPoints: number
  description: string
  requiredMatchCount: number
  countForLottery: boolean
  prizeInfo: string
}>({
  type: ACTIVITY_TYPE.TOURNAMENT,
  title: '',
  coverImage: '',
  format: 1,
  location: '',
  latitude: 31.204737,
  longitude: 121.589774,
  enrollRange: defaultSchedule.enrollRange,
  activityRange: defaultSchedule.activityRange,
  drawTime: defaultSchedule.drawTime,
  maxParticipants: 0,
  feeYuan: 0,
  checkInPoints: 0,
  description: '',
  requiredMatchCount: 0,
  countForLottery: true,
  prizeInfo: ''
})

// 基础校验规则
const baseRules: FormRules = {
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  enrollRange: [{ required: true, message: '请选择报名时间', trigger: 'change' }],
  feeYuan: [{ required: true, message: '请输入报名费用', trigger: 'blur' }],
  checkInPoints: [{ required: true, message: '请输入签到积分', trigger: 'blur' }]
}

// 赛事活动规则 + 地点 + 活动时间
const tournamentRules: FormRules = {
  ...baseRules,
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  locationCoordinate: [{ required: true, message: '请填写经纬度', trigger: 'change' }],
  activityRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

// 抽奖活动规则 + 开奖时间
const lotteryRules: FormRules = {
  ...baseRules,
  drawTime: [{ required: true, message: '请选择开奖时间', trigger: 'change' }]
}

// 根据活动类型切换校验规则
const currentRules = computed<FormRules>(() => {
  return isLottery.value ? lotteryRules : tournamentRules
})

// 切换活动类型时，清理不相关字段
watch(
  () => form.type,
  (newType) => {
    if (newType === ACTIVITY_TYPE.LOTTERY) {
      if (!form.drawTime) {
        const enrollEnd = form.enrollRange?.[1] || new Date()
        form.drawTime = new Date(enrollEnd.getTime() + HOUR_MS)
      }
      form.activityRange = null
      form.location = ''
    } else {
      if (!form.activityRange) {
        const enrollEnd = form.enrollRange?.[1] || new Date()
        const activityStart = new Date(enrollEnd.getTime() + HOUR_MS)
        form.activityRange = [activityStart, new Date(activityStart.getTime() + 3 * HOUR_MS)]
      }
      form.drawTime = null
    }
  }
)

function toDate(timestamp: number | undefined): Date | null {
  if (timestamp === undefined || timestamp === null) return null
  const date = new Date(Number(timestamp))
  return Number.isNaN(date.getTime()) ? null : date
}

// 编辑模式加载详情
async function loadDetail(): Promise<void> {
  if (!isEdit.value) return
  const id = route.params.id as string
  const data = await getActivityDetail(id)
  form.type = data.type || ACTIVITY_TYPE.TOURNAMENT
  form.title = data.title
  form.coverImage = data.coverImage || ''
  form.format = data.format || 1
  form.location = data.location || ''
  form.latitude = data.latitude ?? 31.204737
  form.longitude = data.longitude ?? 121.589774
  const enrollStart = toDate(data.enrollStartTime)
  const enrollEnd = toDate(data.enrollEndTime)
  if (enrollStart && enrollEnd) {
    form.enrollRange = [enrollStart, enrollEnd]
  }
  if (data.activityStartTime != null && data.activityEndTime != null) {
    const activityStart = toDate(data.activityStartTime)
    const activityEnd = toDate(data.activityEndTime)
    if (activityStart && activityEnd) {
      form.activityRange = [activityStart, activityEnd]
    }
  }
  if (data.drawTime) {
    form.drawTime = toDate(data.drawTime)
  }
  form.maxParticipants = data.maxParticipants || 0
  form.feeYuan = data.feeCents / 100
  form.checkInPoints = data.checkInPoints || 0
  form.description = data.description || ''
  form.requiredMatchCount = data.requiredMatchCount || 0
  form.countForLottery = data.countForLottery !== 0
  form.prizeInfo = data.prizeInfo || ''
}

// 提交保存
async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload: ActivityForm = {
        type: form.type,
        title: form.title,
        coverImage: form.coverImage,
        format: form.format,
        location: form.location,
        latitude: form.latitude,
        longitude: form.longitude,
        enrollStartTime: form.enrollRange![0].getTime(),
        enrollEndTime: form.enrollRange![1].getTime(),
        maxParticipants: form.maxParticipants,
        feeCents: yuanToFen(form.feeYuan),
        checkInPoints: isLottery.value ? 0 : form.checkInPoints,
        description: form.description,
        requiredMatchCount: form.requiredMatchCount,
        countForLottery: form.countForLottery,
        prizeInfo: form.prizeInfo
      }

      if (isLottery.value) {
        payload.drawTime = form.drawTime!.getTime()
        // 抽奖活动用报名结束时间作为活动结束时间
        payload.activityEndTime = form.enrollRange![1].getTime()
      } else {
        payload.activityStartTime = form.activityRange![0].getTime()
        payload.activityEndTime = form.activityRange![1].getTime()
      }

      if (isEdit.value) {
        await updateActivity(route.params.id as string, payload)
        ElMessage.success('更新成功')
      } else {
        await createActivity(payload)
        ElMessage.success('创建成功')
      }
      router.push('/activity')
    } finally {
      submitting.value = false
    }
  })
}

function goBack(): void {
  router.push('/activity')
}

onMounted(loadDetail)
</script>

<style scoped lang="scss">
.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: $color-text-secondary;
  line-height: 1.4;
}

.coordinate-row {
  display: flex;
  gap: 12px;
}
</style>
