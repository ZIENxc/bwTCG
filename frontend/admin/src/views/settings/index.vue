<!--
  商家设置页：店铺信息维护 + 账号密码修改（双 Tab）
-->
<template>
  <div class="app-container">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 店铺信息 -->
        <el-tab-pane label="店铺信息" name="shop">
          <el-form
            ref="shopFormRef"
            v-loading="shopLoading"
            :model="shopForm"
            :rules="shopRules"
            label-width="120px"
            style="max-width: 640px"
          >
            <el-form-item label="店铺名称" prop="shopName">
              <el-input v-model="shopForm.shopName" placeholder="请输入店铺名称" />
            </el-form-item>
            <el-form-item label="店铺Logo">
              <Upload v-model="shopForm.logo" :limit="1" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="shopForm.phone" placeholder="联系电话" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="shopForm.email" placeholder="联系邮箱" />
            </el-form-item>
            <el-form-item label="营业时间">
              <el-input v-model="shopForm.businessHours" placeholder="如：10:00-22:00" />
            </el-form-item>
            <el-form-item label="店铺地址">
              <el-input v-model="shopForm.address" placeholder="店铺地址" />
            </el-form-item>
            <el-form-item label="店铺简介">
              <el-input
                v-model="shopForm.introduction"
                type="textarea"
                :rows="4"
                placeholder="店铺简介"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="shopSubmitting" @click="handleSaveShop"
                >保存</el-button
              >
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 账号密码 -->
        <el-tab-pane label="账号密码" name="password">
          <el-form
            ref="pwdFormRef"
            :model="pwdForm"
            :rules="pwdRules"
            label-width="120px"
            style="max-width: 480px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="pwdForm.oldPassword"
                type="password"
                show-password
                placeholder="请输入原密码"
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="pwdForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="pwdForm.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdSubmitting" @click="handleChangePassword"
                >修改密码</el-button
              >
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormItemRule, type FormRules } from 'element-plus'
import { getShopInfo, updateShopInfo, type ShopInfo } from '@/api/settings'
import { changePassword } from '@/api/auth'
import Upload from '@/components/Upload.vue'

const activeTab = ref('shop')

// ===== 店铺信息 =====
const shopFormRef = ref<FormInstance>()
const shopLoading = ref(false)
const shopSubmitting = ref(false)
const shopForm = reactive<ShopInfo>({
  shopName: '',
  logo: '',
  phone: '',
  email: '',
  address: '',
  introduction: '',
  businessHours: ''
})

const shopRules: FormRules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }]
}

async function loadShopInfo(): Promise<void> {
  shopLoading.value = true
  try {
    const info = await getShopInfo()
    Object.assign(shopForm, info)
  } finally {
    shopLoading.value = false
  }
}

async function handleSaveShop(): Promise<void> {
  if (!shopFormRef.value) return
  await shopFormRef.value.validate(async (valid) => {
    if (!valid) return
    shopSubmitting.value = true
    try {
      await updateShopInfo({ ...shopForm })
      ElMessage.success('保存成功')
    } finally {
      shopSubmitting.value = false
    }
  })
}

// ===== 修改密码 =====
const pwdFormRef = ref<FormInstance>()
const pwdSubmitting = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 确认密码自定义校验
const validateConfirm: FormItemRule = {
  validator: (_rule, value: string, callback) => {
    if (value !== pwdForm.newPassword) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  },
  trigger: 'blur'
}

const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 72, message: '密码长度须为 8 到 72 位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, validateConfirm]
}

async function handleChangePassword(): Promise<void> {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdSubmitting.value = true
    try {
      await changePassword({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      })
      ElMessage.success('密码修改成功')
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    } finally {
      pwdSubmitting.value = false
    }
  })
}

onMounted(loadShopInfo)
</script>
