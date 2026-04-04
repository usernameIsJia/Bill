<template>
  <div class="bill-form">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑账单' : '新增账单' }}</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">支出</el-radio>
            <el-radio :label="2">收入</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="来源" prop="source">
          <el-select v-model="form.source" placeholder="请选择来源" clearable @change="handleSourceChange">
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item
          v-if="form.source === '其他'"
          label="自定义来源"
          prop="sourceCustom"
        >
          <el-input v-model="form.sourceCustom" placeholder="请输入来源名称" clearable />
        </el-form-item>

        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0.01"
            :precision="2"
            :step="0.01"
            :step-strictly="true"
            placeholder="请输入金额"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入备注（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '确定创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createBill, updateBill, getBillDetail } from '@/api/bill'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitLoading = ref(false)

// 判断是否为编辑模式
const isEdit = computed(() => {
  return !!route.query.id
})

// 表单数据
const form = reactive({
  type: 1,
  source: '',
  sourceCustom: '',
  amount: null,
  remark: '',
})

// 表单验证规则
const rules = {
  type: [
    { required: true, message: '请选择类型', trigger: 'change' },
  ],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' },
  ],
}

// 来源变更处理
function handleSourceChange() {
  if (form.source !== '其他') {
    form.sourceCustom = ''
  }
}

// 加载详情（编辑模式）
async function loadDetail() {
  if (!isEdit.value) return
  
  try {
    const res = await getBillDetail(route.query.id)
    if (res.code === 200 && res.data) {
      const data = res.data
      form.type = data.type
      form.source = data.source || ''
      form.sourceCustom = data.sourceCustom || ''
      form.amount = parseFloat(data.amount)
      form.remark = data.remark || ''
    }
  } catch (e) {
    ElMessage.error(e.message || '加载详情失败')
  }
}

// 提交表单
async function handleSubmit() {
  await formRef.value?.validate().catch(() => {})
  
  submitLoading.value = true
  try {
    const submitData = {
      type: form.type,
      source: form.source,
      sourceCustom: form.source || form.source === '其他' ? form.sourceCustom : undefined,
      amount: form.amount,
      remark: form.remark,
    }
    
    if (isEdit.value) {
      const res = await updateBill(route.query.id, submitData)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        router.push('/bills')
      }
    } else {
      const res = await createBill(submitData)
      if (res.code === 200) {
        ElMessage.success('创建成功')
        router.push('/bills')
      }
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 取消
function handleCancel() {
  router.back()
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.bill-form {
  padding: 20px;
}

:deep(.el-card__header) {
  background: rgba(255, 255, 255, 0.03);
  border-bottom-color: rgba(255, 255, 255, 0.06);
  color: #f1f5f9;
}

:deep(.el-form-item__label) {
  color: #e2e8f0;
}

:deep(.el-input__wrapper),
:deep(.el-textarea__wrapper),
:deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
:deep(.el-textarea__wrapper:hover),
:deep(.el-select__wrapper:hover) {
  border-color: rgba(125, 211, 252, 0.5);
}

:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.12);
  color: #e2e8f0;
}

:deep(.el-input-number__inner) {
  color: #e2e8f0;
}
</style>
