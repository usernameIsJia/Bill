<template>
  <div class="account-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账户列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增账户
          </el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="账户类型" width="150">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="账户余额" width="150" sortable>
          <template #default="{ row }">
            <span class="text-money">¥{{ parseFloat(row.balance).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" sortable />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑账户' : '新增账户'"
      width="600px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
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
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '确定创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAccountList, deleteAccount, createAccount, updateAccount, getAccountDetail } from '@/api/account'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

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

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getAccountList()
    if (res.code === 200 && res.data) {
      tableData.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 新增
function handleCreate() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑
async function handleEdit(row) {
  isEdit.value = true
  resetForm()
  dialogVisible.value = true
  
  try {
    const res = await getAccountDetail(row.id)
    if (res.code === 200 && res.data) {
      const data = res.data
      form.type = data.type
      form.balance = parseFloat(data.balance)
      form.id = data.id
    }
  } catch (e) {
    ElMessage.error(e.message || '加载详情失败')
  }
}

// 删除
function handleDelete(row) {
  ElMessageBox.confirm('确定要删除这个账户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      const res = await deleteAccount(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    } catch (e) {
      ElMessage.error(e.message || '删除失败')
    }
  })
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
      const res = await updateAccount(form.id, submitData)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadData()
      }
    } else {
      const res = await createAccount(submitData)
      if (res.code === 200) {
        ElMessage.success('创建成功')
        dialogVisible.value = false
        loadData()
      }
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
function resetForm() {
  form.type = ''
  form.balance = 0
  form.id = null
  formRef.value?.clearValidate()
}

// 弹窗关闭后清理
function handleDialogClosed() {
  resetForm()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.account-list {
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.text-money {
  color: var(--color-success);
  font-weight: 500;
  font-size: 15px;
}

:deep(.el-card__header) {
  background: var(--bg-card);
  border-bottom-color: var(--border-color);
}

:deep(.el-card__body) {
  background: var(--bg-card);
  border-color: var(--border-color);
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-text-color: var(--text-primary);
  --el-table-header-bg-color: rgba(255, 255, 255, 0.03);
  --el-table-border-color: var(--border-color);
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.04);
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: rgba(255, 255, 255, 0.01);
}

/* 弹窗样式 */
:deep(.el-dialog) {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
}

:deep(.el-dialog__title),
:deep(.el-dialog__header) {
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-form-item__label) {
  color: var(--text-primary);
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid var(--border-color);
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
:deep(.el-select__wrapper:hover) {
  border-color: var(--color-accent);
}

:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  background: rgba(255, 255, 255, 0.06);
  border-color: var(--border-color);
  color: var(--text-primary);
}

:deep(.el-input-number__inner) {
  color: var(--text-primary);
}
</style>
