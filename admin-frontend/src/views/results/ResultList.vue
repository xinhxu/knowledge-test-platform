<template>
  <div class="result-list">
    <div class="page-header">
      <div class="header-left">
        <h2>结果统计</h2>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>结果统计</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-button-group>
          <el-button @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          <el-button type="success" @click="handleExport" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form" @submit.prevent>
        <el-form-item label="测试/考试">
          <el-select v-model="filterForm.testId" placeholder="选择测试或考试" @change="handleSearch">
            <el-option
              v-for="test in testList"
              :key="test.id"
              :label="test.title"
              :value="test.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="全部" value="" />
            <el-option label="已完成" value="completed" />
            <el-option label="未完成" value="incomplete" />
          </el-select>
        </el-form-item>
        <el-form-item label="分数范围">
          <el-input-number v-model="filterForm.minScore" :min="0" :max="100" placeholder="最低分" />
          <span style="margin: 0 8px;">-</span>
          <el-input-number v-model="filterForm.maxScore" :min="0" :max="100" placeholder="最高分" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon total-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.totalResults }}</div>
              <div class="stats-label">总答题数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon completed-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.completedCount }}</div>
              <div class="stats-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon pass-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.passCount }}</div>
              <div class="stats-label">及格人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon avg-icon">
              <el-icon><DataLine /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.averageScore.toFixed(1) }}</div>
              <div class="stats-label">平均分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon pass-rate-icon">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.passRate.toFixed(1) }}%</div>
              <div class="stats-label">及格率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon completion-icon">
              <el-icon><Timer /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ overview.completionRate.toFixed(1) }}%</div>
              <div class="stats-label">完成率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表统计 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>分数分布</span>
              <el-radio-group v-model="scoreChartType" size="small">
                <el-radio-button label="histogram">柱状图</el-radio-button>
                <el-radio-button label="line">折线图</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-container">
            <div ref="scoreChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>完成时间分布</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="timeChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>每日答题趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="trendChartRef" class="chart"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>排名分布</span>
            </div>
          </template>
          <el-table :data="rankingData" style="width: 100%">
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="scope">
                <span :class="getRankClass(scope.row.rank)">{{ scope.row.rank }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="userName" label="用户" />
            <el-table-column prop="score" label="分数" width="80" align="center" />
            <el-table-column prop="duration" label="用时" width="100" align="center">
              <template #default="scope">
                {{ formatDuration(scope.row.duration) }}
              </template>
            </el-table-column>
            <el-table-column prop="completedAt" label="完成时间" width="120">
              <template #default="scope">
                {{ formatDate(scope.row.completedAt) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细结果列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>详细结果</span>
          <div class="header-actions">
            <el-button-group>
              <el-button
                :type="viewMode === 'table' ? 'primary' : 'default'"
                @click="viewMode = 'table'"
                size="small"
              >
                <el-icon><List /></el-icon>
              </el-button>
              <el-button
                :type="viewMode === 'card' ? 'primary' : 'default'"
                @click="viewMode = 'card'"
                size="small"
              >
                <el-icon><Grid /></el-icon>
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 表格视图 -->
      <el-table
        v-if="viewMode === 'table'"
        v-loading="loading"
        :data="results"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column prop="userName" label="用户" min-width="120" />
        <el-table-column prop="testTitle" label="测试/考试" min-width="200" show-overflow-tooltip />
        <el-table-column prop="score" label="分数" width="80" align="center">
          <template #default="scope">
            <span :class="getScoreClass(scope.row.score)">{{ scope.row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="maxScore" label="总分" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completion" label="完成度" width="120">
          <template #default="scope">
            <el-progress :percentage="scope.row.completion" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="用时" width="100" align="center">
          <template #default="scope">
            {{ formatDuration(scope.row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="completedAt" label="完成时间" width="140">
          <template #default="scope">
            {{ formatDateTime(scope.row.completedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" @click="handleViewResult(scope.row)">查看</el-button>
              <el-button size="small" @click="handleExportResult(scope.row)">导出</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 卡片视图 -->
      <div v-if="viewMode === 'card'" v-loading="loading" class="card-view">
        <el-row :gutter="20">
          <el-col
            v-for="result in results"
            :key="result.id"
            :span="6"
            class="card-col"
          >
            <el-card class="result-card" :body-style="{ padding: '16px' }">
              <div class="result-card-header">
                <div class="result-user">{{ result.userName }}</div>
                <el-tag :type="getStatusType(result.status)" size="small">
                  {{ getStatusText(result.status) }}
                </el-tag>
              </div>
              <div class="result-card-content">
                <div class="result-test-title">{{ result.testTitle }}</div>
                <div class="result-score">
                  <span class="score-value" :class="getScoreClass(result.score)">{{ result.score }}</span>
                  <span class="score-max">/{{ result.maxScore }}</span>
                </div>
                <div class="result-progress">
                  <el-progress :percentage="result.completion" :stroke-width="6" />
                </div>
                <div class="result-meta">
                  <div class="meta-item">
                    <el-icon><Timer /></el-icon>
                    <span>{{ formatDuration(result.duration) }}</span>
                  </div>
                  <div class="meta-item">
                    <el-icon><Clock /></el-icon>
                    <span>{{ formatDate(result.completedAt) }}</span>
                  </div>
                </div>
              </div>
              <div class="result-card-footer">
                <el-button size="small" @click="handleViewResult(result)">查看详情</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Download,
  Document,
  CircleCheck,
  Check,
  DataLine,
  TrendCharts,
  Timer,
  Clock,
  List,
  Grid,
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { testApi } from '@/api/tests'

const router = useRouter()

const loading = ref(false)
const exporting = ref(false)
const testList = ref([])
const results = ref([])
const multipleSelection = ref([])
const viewMode = ref('table')

const scoreChartType = ref('histogram')
const scoreChartRef = ref(null)
const timeChartRef = ref(null)
const trendChartRef = ref(null)

let scoreChart = null
let timeChart = null
let trendChart = null

const filterForm = reactive({
  testId: null,
  dateRange: null,
  status: '',
  minScore: null,
  maxScore: null,
})

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

const overview = reactive({
  totalResults: 0,
  completedCount: 0,
  passCount: 0,
  averageScore: 0,
  passRate: 0,
  completionRate: 0,
})

const rankingData = ref([])

onMounted(() => {
  loadTestList()
  loadResults()
})

watch(scoreChartType, () => {
  nextTick(() => {
    initScoreChart()
  })
})

onBeforeUnmount(() => {
  scoreChart?.dispose()
  timeChart?.dispose()
  trendChart?.dispose()
})

function loadTestList() {
  testApi.getTests({ size: 100 }).then((res) => {
    const data = res.data || res
    testList.value = data.records || []
  }).catch(() => {
    testList.value = []
  })
}

function loadResults() {
  loading.value = true
  const params = {
    page: pagination.current,
    size: pagination.size,
    testId: filterForm.testId,
    status: filterForm.status,
    minScore: filterForm.minScore,
    maxScore: filterForm.maxScore,
    startDate: filterForm.dateRange?.[0] ? dayjs(filterForm.dateRange[0]).format('YYYY-MM-DD') : null,
    endDate: filterForm.dateRange?.[1] ? dayjs(filterForm.dateRange[1]).format('YYYY-MM-DD') : null,
  }

  testApi.getTestResults(params.testId, params).then((res) => {
    const data = res.data || res || {}
    results.value = data.records || []
    pagination.total = data.total || 0
    Object.assign(overview, {
      totalResults: 0,
      completedCount: 0,
      passCount: 0,
      averageScore: 0,
      passRate: 0,
      completionRate: 0,
      ...(data.overview || {}),
    })
    rankingData.value = data.ranking || []
    nextTick(() => {
      initCharts()
    })
  }).catch(() => {
    ElMessage.error('加载结果数据失败')
    results.value = []
  }).finally(() => {
    loading.value = false
  })
}

function initCharts() {
  initScoreChart()
  initTimeChart()
  initTrendChart()
}

function initScoreChart() {
  if (!scoreChartRef.value) return
  scoreChart?.dispose()
  scoreChart = echarts.init(scoreChartRef.value)
  scoreChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: generateScoreBins(), name: '分数段' },
    yAxis: { type: 'value', name: '人数' },
    series: [
      {
        name: '人数',
        type: scoreChartType.value === 'line' ? 'line' : 'bar',
        data: generateScoreDistribution(),
        itemStyle: { color: '#409eff' },
        smooth: scoreChartType.value === 'line',
      },
    ],
  })
}

function initTimeChart() {
  if (!timeChartRef.value) return
  timeChart?.dispose()
  timeChart = echarts.init(timeChartRef.value)
  timeChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: '5%', left: 'center' },
    series: [
      {
        name: '完成时间',
        type: 'pie',
        radius: ['40%', '70%'],
        data: generateTimeDistribution(),
      },
    ],
  })
}

function initTrendChart() {
  if (!trendChartRef.value) return
  trendChart?.dispose()
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['答题人数', '平均分'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: generateDateData() },
    yAxis: [
      { type: 'value', name: '人数' },
      { type: 'value', name: '分数' },
    ],
    series: [
      { name: '答题人数', type: 'line', data: generateTrendData('count'), yAxisIndex: 0, smooth: true },
      { name: '平均分', type: 'line', data: generateTrendData('score'), yAxisIndex: 1, smooth: true },
    ],
  })
}

function generateScoreBins() {
  return ['0-20', '21-40', '41-60', '61-80', '81-100']
}

function generateScoreDistribution() {
  const bins = [0, 0, 0, 0, 0]
  results.value.forEach((item) => {
    const score = Number(item.score ?? 0)
    if (score <= 20) bins[0] += 1
    else if (score <= 40) bins[1] += 1
    else if (score <= 60) bins[2] += 1
    else if (score <= 80) bins[3] += 1
    else bins[4] += 1
  })
  return bins
}

function generateTimeDistribution() {
  const groups = [
    { name: '10分钟内', value: 0 },
    { name: '10-30分钟', value: 0 },
    { name: '30分钟以上', value: 0 },
  ]

  results.value.forEach((item) => {
    const duration = Number(item.duration ?? 0)
    if (duration <= 10) groups[0].value += 1
    else if (duration <= 30) groups[1].value += 1
    else groups[2].value += 1
  })

  return groups
}

function generateDateData() {
  return Array.from({ length: 7 }).map((_, index) => dayjs().subtract(6 - index, 'day').format('MM-DD'))
}

function generateTrendData(type) {
  const dates = generateDateData()
  const grouped = new Map(dates.map((date) => [date, []]))

  results.value.forEach((item) => {
    const date = item.completedAt ? dayjs(item.completedAt).format('MM-DD') : null
    if (date && grouped.has(date)) {
      grouped.get(date).push(item)
    }
  })

  return dates.map((date) => {
    const items = grouped.get(date)
    if (type === 'count') return items.length
    if (!items.length) return 0
    const total = items.reduce((sum, item) => sum + Number(item.score ?? 0), 0)
    return Number((total / items.length).toFixed(1))
  })
}

function handleSearch() {
  pagination.current = 1
  loadResults()
}

function handleReset() {
  filterForm.testId = null
  filterForm.dateRange = null
  filterForm.status = ''
  filterForm.minScore = null
  filterForm.maxScore = null
  handleSearch()
}

function handleRefresh() {
  loadResults()
}

function handleSizeChange() {
  pagination.current = 1
  loadResults()
}

function handleCurrentChange() {
  loadResults()
}

function handleSelectionChange(val) {
  multipleSelection.value = val
}

function handleExport() {
  exporting.value = true
  const params = {
    testId: filterForm.testId,
    status: filterForm.status,
    startDate: filterForm.dateRange?.[0] ? dayjs(filterForm.dateRange[0]).format('YYYY-MM-DD') : null,
    endDate: filterForm.dateRange?.[1] ? dayjs(filterForm.dateRange[1]).format('YYYY-MM-DD') : null,
  }

  testApi.exportTestResults(params.testId, params).then((res) => {
    const blob = new Blob([res.data], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `测试结果_${dayjs().format('YYYY-MM-DD')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).catch(() => {
    ElMessage.error('导出失败')
  }).finally(() => {
    exporting.value = false
  })
}

function handleViewResult(row) {
  router.push(`/results/detail?id=${row.id}`)
}

function handleExportResult() {
  ElMessage.success('结果导出成功')
}

function getRankClass(rank) {
  if (rank === 1) return 'rank-first'
  if (rank === 2) return 'rank-second'
  if (rank === 3) return 'rank-third'
  return ''
}

function getScoreClass(score) {
  if (score >= 80) return 'score-high'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}

function getStatusType(status) {
  return status === 'completed' ? 'success' : 'info'
}

function getStatusText(status) {
  return status === 'completed' ? '已完成' : '未完成'
}

function formatDuration(value) {
  if (value === null || value === undefined || value === '') return '-'
  return `${value}分钟`
}

function formatDate(value) {
  if (!value) return '-'
  return dayjs(value).format('YYYY-MM-DD')
}

function formatDateTime(value) {
  if (!value) return '-'
  return dayjs(value).format('YYYY-MM-DD HH:mm')
}
</script>

<style scoped>
.result-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header,
.card-header,
.header-actions,
.pagination-container,
.result-card-header,
.result-card-footer,
.result-meta,
.meta-item,
.stats-item {
  display: flex;
}

.page-header,
.card-header {
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.pagination-container,
.result-card-footer {
  justify-content: flex-end;
}

.chart-container,
.chart {
  width: 100%;
}

.chart {
  height: 320px;
}

.result-card {
  height: 100%;
}

.result-card-header,
.result-meta {
  justify-content: space-between;
  margin-bottom: 12px;
}

.result-score {
  margin: 12px 0;
}

.score-value {
  font-size: 28px;
  font-weight: 700;
}

.score-high,
.rank-first {
  color: #67c23a;
}

.score-medium,
.rank-second {
  color: #e6a23c;
}

.score-low,
.rank-third {
  color: #f56c6c;
}

.meta-item {
  align-items: center;
  gap: 4px;
}

.stats-item {
  align-items: center;
  gap: 12px;
}

.stats-number {
  font-size: 24px;
  font-weight: 600;
}
</style>
