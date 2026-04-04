<template>
  <div class="home-view">
    <el-row :gutter="20">
      <!-- 收支情况统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>💰 收支情况统计</span>
            </div>
          </template>
          <div ref="billChartRef" class="chart-container" />
        </el-card>
      </el-col>

      <!-- 账户余额统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>💳 账户余额统计</span>
            </div>
          </template>
          <div ref="accountChartRef" class="chart-container" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h3>快捷操作</h3>
      <el-space wrap>
        <el-button type="primary" @click="goToBills">
          <el-icon><Money /></el-icon>
          账单管理
        </el-button>
        <el-button type="success" @click="goToAccounts">
          <el-icon><Wallet /></el-icon>
          账户管理
        </el-button>
      </el-space>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { Money, Wallet } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getBillStats, getAccountStats } from '@/api/stats'

const router = useRouter()
const billChartRef = ref(null)
const accountChartRef = ref(null)
let billChart = null
let accountChart = null

function goToBills() {
  router.push('/bills')
}

function goToAccounts() {
  router.push('/accounts')
}

// 初始化收支统计图表
async function initBillChart() {
  try {
    const res = await getBillStats()
    if (res.code === 200 && res.data) {
      const data = res.data
      
      // 准备数据：支出和收入按来源分组
      const expenseData = data.expenseBySource || []
      const incomeData = data.incomeBySource || []
      
      const categories = [...new Set([
        ...expenseData.map(item => item.source),
        ...incomeData.map(item => item.source)
      ])]
      
      const expenseValues = categories.map(cat => {
        const item = expenseData.find(d => d.source === cat)
        return item ? parseFloat(item.amount) : 0
      })
      
      const incomeValues = categories.map(cat => {
        const item = incomeData.find(d => d.source === cat)
        return item ? parseFloat(item.amount) : 0
      })
      
      if (billChartRef.value) {
        billChart = echarts.init(billChartRef.value)
        
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            formatter: '{b}<br/>{a0}: ¥{c0}<br/>{a1}: ¥{c1}'
          },
          legend: {
            data: ['支出', '收入'],
            bottom: 10,
            textStyle: {
              color: getComputedStyle(document.documentElement).getPropertyValue('--text-primary').trim()
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '15%',
            top: '10%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: categories,
            axisLabel: {
              interval: 0,
              rotate: 30,
              color: getComputedStyle(document.documentElement).getPropertyValue('--text-secondary').trim()
            }
          },
          yAxis: {
            type: 'value',
            axisLabel: {
              formatter: '¥{value}',
              color: getComputedStyle(document.documentElement).getPropertyValue('--text-secondary').trim()
            },
            splitLine: {
              lineStyle: {
                color: getComputedStyle(document.documentElement).getPropertyValue('--border-color').trim()
              }
            }
          },
          series: [
            {
              name: '支出',
              type: 'bar',
              data: expenseValues,
              itemStyle: {
                color: getComputedStyle(document.documentElement).getPropertyValue('--color-danger').trim()
              }
            },
            {
              name: '收入',
              type: 'bar',
              data: incomeValues,
              itemStyle: {
                color: getComputedStyle(document.documentElement).getPropertyValue('--color-success').trim()
              }
            }
          ]
        }
        
        billChart.setOption(option)
      }
    }
  } catch (e) {
    console.error('加载收支统计失败:', e)
  }
}

// 初始化账户余额统计图表
async function initAccountChart() {
  try {
    const res = await getAccountStats()
    if (res.code === 200 && res.data) {
      const data = res.data.accounts || []
      
      if (accountChartRef.value) {
        accountChart = echarts.init(accountChartRef.value)
        
        const option = {
          tooltip: {
            trigger: 'item',
            formatter: '{b}: ¥{c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left',
            textStyle: {
              color: getComputedStyle(document.documentElement).getPropertyValue('--text-primary').trim()
            }
          },
          series: [
            {
              name: '账户余额',
              type: 'pie',
              radius: '60%',
              data: data.map(item => ({
                name: item.type,
                value: parseFloat(item.balance)
              })),
              emphasis: {
                itemStyle: {
                  shadowBlur: 10,
                  shadowOffsetX: 0,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              label: {
                formatter: '{b}\n¥{c}',
                color: getComputedStyle(document.documentElement).getPropertyValue('--text-primary').trim()
              }
            }
          ]
        }
        
        accountChart.setOption(option)
      }
    }
  } catch (e) {
    console.error('加载账户统计失败:', e)
  }
}

// 监听主题切换
function watchThemeChange() {
  const observer = new MutationObserver(() => {
    nextTick(() => {
      if (billChart) {
        billChart.dispose()
        initBillChart()
      }
      if (accountChart) {
        accountChart.dispose()
        initAccountChart()
      }
    })
  })
  
  observer.observe(document.documentElement, {
    attributes: true,
    attributeFilter: ['style']
  })
}

onMounted(async () => {
  await nextTick()
  await initBillChart()
  await initAccountChart()
  watchThemeChange()
})
</script>

<style scoped>
.home-view {
  padding: 24px;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  transition: color 0.3s ease;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.quick-actions {
  margin-top: 24px;
  padding: 20px 0;
}

.quick-actions h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: var(--text-primary);
  transition: color 0.3s ease;
}

:deep(.el-card) {
  background: var(--bg-card);
  border-color: var(--border-color);
  transition: all 0.3s ease;
}

:deep(.el-card__body) {
  background: var(--bg-card);
  border-color: var(--border-color);
}

/* 添加过渡动画 */
* {
  transition: background-color 0.3s ease, color 0.3s ease, border-color 0.3s ease;
}
</style>
