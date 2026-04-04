<template>
  <div class="bill-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账单列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增账单
          </el-button>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="类型">
          <el-select v-model="filterForm.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="支出" :value="1" />
            <el-option label="收入" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'danger' : 'success'">
              {{ row.type === 1 ? '支出' : '收入' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="120">
          <template #default="{ row }">
            <span>{{ getSourceName(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" sortable>
          <template #default="{ row }">
            <span :class="row.type === 1 ? 'text-danger' : 'text-success'">
              {{ row.type === 1 ? '-' : '+' }}¥{{ parseFloat(row.amount).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" sortable />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑账单' : '新增账单'"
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

        <el-form-item label="关联账户" prop="accountId">
          <el-select v-model="form.accountId" placeholder="请选择关联账户" style="width: 100%">
            <el-option
              v-for="account in accountList"
              :key="account.id"
              :label="`${account.type} (余额：¥${parseFloat(account.balance).toFixed(2)})`"
              :value="account.id"
            />
          </el-select>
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
import { getBillPage, deleteBill, createBill, updateBill, getBillDetail } from '@/api/bill'
import { getAccountList } from '@/api/account'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)
const accountList = ref([])

const filterForm = reactive({
  type: null,
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
})

// 表单数据
const form = reactive({
  type: 1,
  source: '',
  sourceCustom: '',
  accountId: null,
  amount: null,
  remark: '',
})

// 表单验证规则
const rules = {
  type: [
    { required: true, message: '请选择类型', trigger: 'change' },
  ],
  accountId: [
    { required: true, message: '请选择关联账户', trigger: 'change' },
  ],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' },
  ],
}

// 获取来源名称
function getSourceName(row) {
  if (row.source === '其他' && row.sourceCustom) {
    return row.sourceCustom
  }
  return row.source || '-'
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...(filterForm.type !== null && { type: filterForm.type }),
    }
    const res = await getBillPage(params)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 重置筛选
function handleReset() {
  filterForm.type = null
  pagination.pageNum = 1
  loadData()
}

// 新增
async function handleCreate() {
  isEdit.value = false
  resetForm()
  await loadAccountList()
  dialogVisible.value = true
}

// 编辑
async function handleEdit(row) {
  isEdit.value = true
  resetForm()
  await loadAccountList()
  dialogVisible.value = true
  
  try {
    const res = await getBillDetail(row.id)
    if (res.code === 200 && res.data) {
      const data = res.data
      form.type = data.type
      form.source = data.source || ''
      form.sourceCustom = data.sourceCustom || ''
      form.accountId = data.accountId
      form.amount = parseFloat(data.amount)
      form.remark = data.remark || ''
    }
  } catch (e) {
    ElMessage.error(e.message || '加载详情失败')
  }
}

// 加载账户列表
async function loadAccountList() {
  try {
    const res = await getAccountList()
    if (res.code === 200 && res.data) {
      accountList.value = res.data
      // 如果没有账户，提示先创建账户
      if (accountList.value.length === 0 && !isEdit.value) {
        ElMessageBox.confirm(
          '暂无可用账户，请先创建账户后再添加账单',
          '提示',
          {
            confirmButtonText: '去创建账户',
            cancelButtonText: '取消',
            type: 'warning',
          }
        ).then(() => {
          dialogVisible.value = false
          router.push('/accounts')
        }).catch(() => {
          // 用户取消
        })
      }
    }
  } catch (e) {
    console.error('加载账户列表失败:', e)
  }
}

// 删除
function handleDelete(row) {
  ElMessageBox.confirm('确定要删除这条账单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      const res = await deleteBill(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    } catch (e) {
      ElMessage.error(e.message || '删除失败')
    }
  })
}

// 来源变更处理
function handleSourceChange() {
  if (form.source !== '其他') {
    form.sourceCustom = ''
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
      accountId: form.accountId,
      amount: form.amount,
      remark: form.remark,
    }
    
    if (isEdit.value) {
      const res = await updateBill(form.id, submitData)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadData()
      }
    } else {
      const res = await createBill(submitData)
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
  form.type = 1
  form.source = ''
  form.sourceCustom = ''
  form.accountId = null
  form.amount = null
  form.remark = ''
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
.bill-list {
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  margin-bottom: 20px;
}

.text-danger {
  color: var(--color-danger);
  font-weight: 500;
}

.text-success {
  color: var(--color-success);
  font-weight: 500;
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

:deep(.el-pagination) {
  --el-pagination-bg-color: var(--bg-card);
  --el-pagination-text-color: var(--text-primary);
  --el-pagination-button-color: var(--text-primary);
  --el-pagination-hover-color: var(--color-accent);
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
:deep(.el-textarea__wrapper),
:deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid var(--border-color);
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
:deep(.el-textarea__wrapper:hover),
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
