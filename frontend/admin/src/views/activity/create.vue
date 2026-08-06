<!--
  创建/编辑活动表单：基础信息 + 时间 + 报名配置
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
        :rules="rules"
        label-width="120px"
        style="max-width: 720px"
      >
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="活动类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="tournament">赛事</el-radio>
            <el-radio value="gathering">聚会</el-radio>
            <el-radio value="release">发售后</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="活动封面">
          <Upload v-model="form.coverImage" :limit="1" tip="建议尺寸 750x400，不超过 5MB" />
        </el-form-item>

        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>

        <el-form-item label="报名时间" prop="enrollRange">
          <el-date-picker
            v-model="form.enrollRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="报名开始"
            end-placeholder="报名结束"
            value-format="x"
          />
        </el-form-item>

        <el-form-item label="活动时间" prop="activityRange">
          <el-date-picker
            v-model="form.activityRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="活动开始"
            end-placeholder="活动结束"
            value-format="x"
          />
        </el-form-item>

        <el-form-item label="人数上限">
          <el-input-number v-model="form.maxParticipants" :min="0" :max="9999" />
          <span class="form-tip">0 表示不限</span>
        </el-form-item>

        <el-form-item label="报名费用（元）" prop="feeYuan">
          <el-input-number v-model="form.feeYuan" :min="0" :precision="2" :controls="false" />
          <span class="form-tip">0 表示免费</span>
        </el-form-item>

        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="活动详情说明" />
        </el-form-item>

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
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { createActivity, updateActivity, getActivityDetail, type ActivityForm, type ActivityType } from '@/api/activity'
import { yuanToFen } from '@/utils/format'
import Upload from '@/components/Upload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

// 是否编辑模式
const isEdit = computed(() => !!route.params.id)

// 表单数据：含范围时间字段
const form = reactive<{
  title: string
  type: ActivityType
  coverImage: string
  location: string
  enrollRange: [string, string] | null
  activityRange: [string, string] | null
  maxParticipants: number
  feeYuan: number
  description: string
  requiredMatchCount: number
}>({
  title: '',
  type: 'tournament',
  coverImage: '',
  location: '',
  enrollRange: null,
  activityRange: null,
  maxParticipants: 0,
  feeYuan: 0,
  description: '',
  requiredMatchCount: 0
})

// 校验规则：报名/活动时间必填
const rules: FormRules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  enrollRange: [{ required: true, message: '请选择报名时间', trigger: 'change' }],
  activityRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }],
  feeYuan: [{ required: true, message: '请输入报名费用', trigger: 'blur' }]
}

// 编辑模式加载详情
async function loadDetail(): Promise<void> {
  if (!isEdit.value) return
  const id = Number(route.params.id)
  const data = await getActivityDetail(id)
  form.title = data.title
  form.type = data.type
  form.coverImage = data.coverImage || ''
  form.location = data.location || ''
  form.enrollRange = [String(data.enrollStartTime), String(data.enrollEndTime)]
  form.activityRange = [String(data.activityStartTime), String(data.activityEndTime)]
  form.maxParticipants = data.maxParticipants || 0
  form.feeYuan = data.fee / 100
  form.description = data.description || ''
  form.requiredMatchCount = data.requiredMatchCount || 0
}

// 提交保存
async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload: ActivityForm = {
        title: form.title,
        type: form.type,
        coverImage: form.coverImage,
        location: form.location,
        enrollStartTime: Number(form.enrollRange![0]),
        enrollEndTime: Number(form.enrollRange![1]),
        activityStartTime: Number(form.activityRange![0]),
        activityEndTime: Number(form.activityRange![1]),
        maxParticipants: form.maxParticipants,
        fee: yuanToFen(form.feeYuan),
        description: form.description,
        requiredMatchCount: form.requiredMatchCount
      }
      if (isEdit.value) {
        await updateActivity(Number(route.params.id), payload)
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
}
</style>
