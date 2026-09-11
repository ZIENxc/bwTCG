<!--
  发布/编辑商品页：基础信息 + 图片上传 + 规格管理
-->
<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">{{ isEdit ? '编辑商品' : '发布商品' }}</div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 760px"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入商品名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="商品分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 200px">
            <el-option label="单卡" value="card" />
            <el-option label="配件" value="accessory" />
            <el-option label="补充包" value="booster" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="商品封面">
          <Upload v-model="form.coverImage" :limit="1" tip="建议正方形，不超过 5MB" />
        </el-form-item>

        <el-form-item label="商品图片">
          <Upload v-model="form.images" :limit="6" multiple tip="最多 6 张，不超过 5MB" />
        </el-form-item>

        <el-form-item label="价格（元）" prop="priceYuan">
          <el-input-number v-model="form.priceYuan" :min="0" :precision="2" :controls="false" />
        </el-form-item>

        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :max="999999" />
        </el-form-item>

        <el-form-item label="积分支付">
          <el-radio-group v-model="form.pointsPaymentMode">
            <el-radio :value="0">仅现金</el-radio>
            <el-radio :value="1">现金 + 积分</el-radio>
            <el-radio :value="2">仅积分兑换</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          v-if="form.pointsPaymentMode > 0"
          :label="form.pointsPaymentMode === 2 ? '每件所需积分' : '每件积分上限'"
        >
          <el-input-number v-model="form.maxPointsPerItem" :min="1" :max="99999999" />
          <span class="form-tip">1 积分抵扣 1 分人民币，运费不参与抵扣</span>
        </el-form-item>

        <el-form-item label="限购数量">
          <el-input-number v-model="form.purchaseLimit" :min="0" :max="9999" />
          <span class="form-tip">0 表示不限购，每个小程序账号累计最多可购买该数量</span>
        </el-form-item>

        <el-form-item label="配送方式">
          <el-checkbox v-model="form.supportExpress">支持快递邮寄</el-checkbox>
          <el-checkbox v-model="form.supportPickup">支持到店自提</el-checkbox>
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            placeholder="商品详情说明"
          />
        </el-form-item>

        <el-form-item label="商品规格">
          <SpecEditor v-model="form.specs" />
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
import {
  createProduct,
  updateProduct,
  getProductDetail,
  type ProductForm,
  type ProductCategory,
  type ProductSpec
} from '@/api/product'
import { yuanToFen, formatPrice } from '@/utils/format'
import Upload from '@/components/Upload.vue'
import SpecEditor from '@/components/SpecEditor.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

/** 分类字符串与ID的映射 */
const CATEGORY_ID_MAP: Record<ProductCategory, number> = {
  card: 1,
  accessory: 2,
  booster: 3,
  other: 4
}
const ID_CATEGORY_MAP: Record<number, ProductCategory> = {
  1: 'card',
  2: 'accessory',
  3: 'booster',
  4: 'other'
}

const form = reactive<{
  name: string
  category: ProductCategory
  coverImage: string
  images: string[]
  priceYuan: number
  stock: number
  purchaseLimit: number
  supportExpress: boolean
  supportPickup: boolean
  description: string
  specs: ProductSpec[]
  pointsPaymentMode: number
  maxPointsPerItem: number
}>({
  name: '',
  category: 'card',
  coverImage: '',
  images: [],
  priceYuan: 0,
  stock: 0,
  purchaseLimit: 0,
  supportExpress: true,
  supportPickup: true,
  description: '',
  specs: [],
  pointsPaymentMode: 0,
  maxPointsPerItem: 0
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  priceYuan: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

// 编辑模式加载详情
async function loadDetail(): Promise<void> {
  if (!isEdit.value) return
  const data = await getProductDetail(route.params.id as string)
  form.name = data.name
  form.category = data.categoryId ? ID_CATEGORY_MAP[data.categoryId] || 'other' : 'other'
  form.coverImage = data.coverImage || ''
  form.images = data.images || []
  form.priceYuan = Number(formatPrice(data.basePrice))
  form.stock = data.totalStock
  form.purchaseLimit = data.purchaseLimit || 0
  form.supportExpress = data.supportExpress !== 0
  form.supportPickup = data.supportPickup !== 0
  form.description = data.description || ''
  form.pointsPaymentMode = data.pointsPaymentMode || 0
  form.maxPointsPerItem = data.maxPointsPerItem || 0
  form.specs = data.specs || []
}

// 提交保存
async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload: ProductForm = {
        name: form.name,
        categoryId: CATEGORY_ID_MAP[form.category],
        coverImage: form.coverImage,
        images: form.images,
        basePrice: yuanToFen(form.priceYuan),
        totalStock: form.stock,
        purchaseLimit: form.purchaseLimit,
        supportExpress: form.supportExpress ? 1 : 0,
        supportPickup: form.supportPickup ? 1 : 0,
        description: form.description,
        isMultiSpec: form.specs.length > 0 ? 1 : 0,
        pointsPaymentMode: form.pointsPaymentMode,
        maxPointsPerItem: form.pointsPaymentMode > 0 ? form.maxPointsPerItem : 0,
        specs: form.specs
      }
      if (isEdit.value) {
        await updateProduct(route.params.id as string, payload)
        ElMessage.success('更新成功')
      } else {
        await createProduct(payload)
        ElMessage.success('发布成功')
      }
      router.push('/product')
    } finally {
      submitting.value = false
    }
  })
}

function goBack(): void {
  router.push('/product')
}

onMounted(loadDetail)
</script>
