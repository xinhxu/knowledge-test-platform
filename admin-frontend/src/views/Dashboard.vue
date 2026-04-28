<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalUsers }}</div>
              <div class="stats-label">总用户数</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.userGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon question-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalQuestions }}</div>
              <div class="stats-label">总题目数</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.questionGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon exam-icon">
              <el-icon><Edit /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalExams }}</div>
              <div class="stats-label">总考试数</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.examGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon test-icon">
              <el-icon><Tickets /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalTests }}</div>
              <div class="stats-label">总测试数</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.testGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon instance-icon">
              <el-icon><Copy /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalInstances }}</div>
              <div class="stats-label">测试实例</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.instanceGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon category-icon">
              <el-icon><Folder /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalCategories }}</div>
              <div class="stats-label">总分类数</div>
              <div class="stats-change">
                <span class="increase">+{{ stats.categoryGrowth }}%</span>
                <span class="period">较上月</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-container">
            <div ref="userChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>测试参与趋势</span>
              <el-radio-group v-model="testTimeRange" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-container">
            <div ref="testChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>分类占比</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="categoryChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>测试类型分布</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="typeChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="recent-row">
      <el-col :span="8">
        <el-card class="recent-card">
          <template #header>
            <div class="card-header">
              <span>最近测试</span>
              <el-link type="primary" @click="goToTests">查看全部</el-link>
            </div>
          </template>
          <el-table :data="recentTests" style="width: 100%">
            <el-table-column prop="title" label="测试标题" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag :type="getTestStatusType(scope.row.status)">
                  {{ getTestStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="participants" label="参与" width="60" align="center" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="recent-card">
          <template #header>
            <div class="card-header">
              <span>最近考试</span>
              <el-link type="primary" @click="goToExams">查看全部</el-link>
            </div>
          </template>
          <el-table :data="recentExams" style="width: 100%">
            <el-table-column prop="title" label="考试标题" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag :type="getExamStatusType(scope.row.status)">
                  {{ getExamStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="participants" label="参与" width="60" align="center" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="recent-card">
          <template #header>
            <div class="card-header">
              <span>最近用户</span>
              <el-link type="primary" @click="goToUsers">查看全部</el-link>
            </div>
          </template>
          <el-table :data="recentUsers" style="width: 100%">
            <el-table-column prop="username" label="用户名" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="60">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastLogin" label="登录" width="80">
              <template #default="scope">
                {{ formatShortDate(scope.row.lastLogin) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const router = useRouter()

const timeRange = ref('month')
const testTimeRange = ref('month')

const stats = ref({
  totalUsers: 1256,
  userGrowth: 12.5,
  totalQuestions: 324,
  questionGrowth: 8.3,
  totalExams: 45,
  examGrowth: 15.2,
  totalTests: 78,
  testGrowth: 22.1,
  totalInstances: 1456,
  instanceGrowth: 18.7,
  totalCategories: 12,
  categoryGrowth: 5.0,
})

const recentTests = ref([
  {
    id: 1,
    title: '性格倾向测试',
    status: 'published',
    participants: 234,
    createdAt: '2024-01-15',
  },
  {
    id: 2,
    title: '学习能力测评',
    status: 'draft',
    participants: 0,
    createdAt: '2024-01-14',
  },
  {
    id: 3,
    title: '团队协作测试',
    status: 'published',
    participants: 167,
    createdAt: '2024-01-13',
  },
])

const recentExams = ref([
  {
    id: 1,
    title: 'MBTI人格测试',
    status: 'published',
    participants: 156,
    createdAt: '2024-01-15',
  },
  {
    id: 2,
    title: '职业倾向测试',
    status: 'draft',
    participants: 0,
    createdAt: '2024-01-14',
  },
  {
    id: 3,
    title: '情商测试',
    status: 'published',
    participants: 89,
    createdAt: '2024-01-13',
  },
])

const recentUsers = ref([
  {
    id: 1,
    username: 'testuser1',
    email: 'test1@example.com',
    status: 'active',
    lastLogin: '2024-01-15',
  },
  {
    id: 2,
    username: 'testuser2',
    email: 'test2@example.com',
    status: 'active',
    lastLogin: '2024-01-14',
  },
  {
    id: 3,
    username: 'testuser3',
    email: 'test3@example.com',
    status: 'inactive',
    lastLogin: '2024-01-10',
  },
])

const userChartRef = ref(null)
const testChartRef = ref(null)
const categoryChartRef = ref(null)
const typeChartRef = ref(null)

let userChart = null
let testChart = null
let categoryChart = null
let typeChart = null

onMounted(() => {
  nextTick(() => {
    initUserChart()
    initTestChart()
    initCategoryChart()
    initTypeChart()
  })
})

onBeforeUnmount(() => {
  if (userChart) {
    userChart.dispose()
  }
  if (testChart) {
    testChart.dispose()
  }
  if (categoryChart) {
    categoryChart.dispose()
  }
  if (typeChart) {
    typeChart.dispose()
  }
})

function initUserChart() {
  if (!userChartRef.value) return

  userChart = echarts.init(userChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985',
        },
      },
    },
    legend: {
      data: ['新增用户', '活跃用户'],
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: generateMonthData(),
    },
    yAxis: {
      type: 'value',
    },
    series: [
      {
        name: '新增用户',
        type: 'line',
        stack: '总量',
        areaStyle: {
          opacity: 0.3,
        },
        emphasis: {
          focus: 'series',
        },
        data: generateUserData('new'),
      },
      {
        name: '活跃用户',
        type: 'line',
        stack: '总量',
        areaStyle: {
          opacity: 0.3,
        },
        emphasis: {
          focus: 'series',
        },
        data: generateUserData('active'),
      },
    ],
  }

  userChart.setOption(option)
}

function initTestChart() {
  if (!testChartRef.value) return

  testChart = echarts.init(testChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985',
        },
      },
    },
    legend: {
      data: ['测试参与', '完成数量'],
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: generateMonthData(),
    },
    yAxis: {
      type: 'value',
    },
    series: [
      {
        name: '测试参与',
        type: 'line',
        stack: '总量',
        areaStyle: {
          opacity: 0.3,
        },
        emphasis: {
          focus: 'series',
        },
        data: generateTestData('participate'),
      },
      {
        name: '完成数量',
        type: 'line',
        stack: '总量',
        areaStyle: {
          opacity: 0.3,
        },
        emphasis: {
          focus: 'series',
        },
        data: generateTestData('complete'),
      },
    ],
  }

  testChart.setOption(option)
}

function initCategoryChart() {
  if (!categoryChartRef.value) return

  categoryChart = echarts.init(categoryChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
    },
    legend: {
      top: '5%',
      left: 'center',
    },
    series: [
      {
        name: '分类占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: {
          show: false,
          position: 'center',
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold',
          },
        },
        labelLine: {
          show: false,
        },
        data: [
          { value: 1048, name: 'MBTI测试' },
          { value: 735, name: '职业倾向' },
          { value: 580, name: '情商测试' },
          { value: 484, name: '性格测试' },
          { value: 300, name: '其他' },
        ],
      },
    ],
  }

  categoryChart.setOption(option)
}

function initTypeChart() {
  if (!typeChartRef.value) return

  typeChart = echarts.init(typeChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
    },
    legend: {
      top: '5%',
      left: 'center',
    },
    series: [
      {
        name: '测试类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: {
          show: false,
          position: 'center',
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold',
          },
        },
        labelLine: {
          show: false,
        },
        data: [
          { value: 856, name: '答题测试' },
          { value: 432, name: '问卷调查' },
          { value: 298, name: '能力测评' },
          { value: 123, name: '其他' },
        ],
      },
    ],
  }

  typeChart.setOption(option)
}

function generateMonthData() {
  const months = []
  for (let i = 11; i >= 0; i--) {
    const date = dayjs().subtract(i, 'month')
    months.push(date.format('MM月'))
  }
  return months
}

function generateUserData(type) {
  const data = []
  for (let i = 0; i < 12; i++) {
    if (type === 'new') {
      data.push(Math.floor(Math.random() * 100) + 50)
    } else {
      data.push(Math.floor(Math.random() * 200) + 100)
    }
  }
  return data
}

function generateTestData(type) {
  const data = []
  for (let i = 0; i < 12; i++) {
    if (type === 'participate') {
      data.push(Math.floor(Math.random() * 300) + 100)
    } else {
      data.push(Math.floor(Math.random() * 250) + 80)
    }
  }
  return data
}

function getTestStatusType(status) {
  const types = {
    draft: 'info',
    published: 'success',
    closed: 'danger',
  }
  return types[status] || 'info'
}

function getTestStatusText(status) {
  const texts = {
    draft: '草稿',
    published: '已发布',
    closed: '已关闭',
  }
  return texts[status] || '未知'
}

function getExamStatusType(status) {
  return getTestStatusType(status)
}

function getExamStatusText(status) {
  return getTestStatusText(status)
}

function getStatusType(status) {
  const types = {
    active: 'success',
    inactive: 'danger',
    suspended: 'warning',
  }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = {
    active: '正常',
    inactive: '停用',
    suspended: '暂停',
  }
  return texts[status] || '未知'
}

function formatDate(dateString) {
  return dayjs(dateString).format('MM-DD')
}

function formatShortDate(dateString) {
  return dayjs(dateString).format('MM-DD')
}

function goToTests() {
  router.push('/tests')
}

function goToExams() {
  router.push('/exams')
}

function goToUsers() {
  router.push('/users')
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  height: 120px;
  border-radius: 8px;
}

.stats-item {
  display: flex;
  align-items: center;
  height: 100%;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.user-icon {
  background-color: #ecf5ff;
  color: #409eff;
}

.question-icon {
  background-color: #f0f9ff;
  color: #1890ff;
}

.exam-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.test-icon {
  background-color: #f0f9ff;
  color: #1890ff;
}

.instance-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.category-icon {
  background-color: #fff7e6;
  color: #fa8c16;
}

.stats-icon .el-icon {
  font-size: 24px;
}

.stats-content {
  flex: 1;
}

.stats-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.stats-change {
  display: flex;
  align-items: center;
}

.increase {
  color: #67c23a;
  font-size: 12px;
  margin-right: 4px;
}

.period {
  color: #c0c4cc;
  font-size: 12px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: calc(100% - 40px);
}

.chart {
  width: 100%;
  height: 100%;
}

.recent-card {
  height: 400px;
}
</style>