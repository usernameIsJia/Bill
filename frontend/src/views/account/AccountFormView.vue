<template>
  <div class="account-form">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑账户' : '新增账户' }}</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="账户类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择账户类型" style="width: 100%">
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
          </el-select>
        </el-form-item>

        <el-form-item label="账户余额" prop="balance">
          <el-input-number
            v-model="form.balance"
            :min="0"
            :precision="2"
            :step="0.01"
            :step-strictly="true"
            placeholder="请输入账户余额"
            style="width: 100%"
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
import { createAccount, updateAccount, getAccountDetail } from '@/api/account'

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
  type: '',
  balance: 0,
})

// 表单验证规则
const rules = {
  type: [
    { required: true, message: '请选择账户类型', trigger: 'change' },
  ],
  balance: [
    { required: true, message: '请输入账户余额', trigger: 'blur' },
  ],
}

// 加载详情（编辑模式）
async function loadDetail() {
  if (!isEdit.value) return
  
  try {
    const res = await getAccountDetail(route.query.id)
    if (res.code === 200 && res.data) {
      const data = res.data
      form.type = data.type
      form.balance = parseFloat(data.balance)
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
      balance: form.balance,
    }
    
    if (isEdit.value) {
      const res = await updateAccount(route.query.id, submitData)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        router.push('/accounts')
      }
    } else {
      const res = await createAccount(submitData)
      if (res.code === 200) {
        ElMessage.success('创建成功')
        router.push('/accounts')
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
.account-form {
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
:deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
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
