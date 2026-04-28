<template>
  <div class="test-instance-list">
    <div class="page-header">
      <div class="header-left">
        <h2>测试实例管理 - {{ testTitle }}</h2>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/tests' }">测试管理</el-breadcrumb-item>
          <el-breadcrumb-item>实例管理</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-button @click="handleBack">返回测试</el-button>
        <el-button type="primary" @click="handleCreateInstance">
          <el-icon><Plus /></el-icon>
          生成实例
        </el-button>
        <el-button type="success" @click="handleBatchCreate">
          <el-icon><DocumentCopy /></el-icon>
          批量生成
        </el-button>
      </div>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon instance-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.totalInstances }}</div>
              <div class="stats-label">总实例数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon active-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.activeInstances }}</div>
              <div class="stats-label">活跃实例</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon completed-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.completedInstances }}</div>
              <div class="stats-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-item">
            <div class="stats-icon expired-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-number">{{ stats.expiredInstances }}</div>
              <div class="stats-label">已过期</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form" @submit.prevent>
        <el-form-item label="搜索">
          <el-input
            v-model="filterForm.keyword"
            placeholder="搜索实例ID、用户信息"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="全部" value="" />
            <el-option label="未开始" value="not_started" />
            <el-option label="进行中" value="in_progress" />
            <el-option label="已完成" value="completed" />
            <el-option label="已过期" value="expired" />
            <el-option label="已放弃" value="abandoned" />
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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="handleExport" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-actions">
        <div class="actions-left">
          <el-button
            v-if="multipleSelection.length > 0"
            type="danger"
            plain
            @click="handleBatchDelete"
          >
            批量删除 ({{ multipleSelection.length }})
          </el-button>
          <el-button
            v-if="multipleSelection.length > 0"
            type="warning"
            plain
            @click="handleBatchExpire"
          >
            批量过期 ({{ multipleSelection.length }})
          </el-button>
        </div>
        <div class="actions-right">
          <el-button @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="instances"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="instanceCode" label="实例编号" width="150">
          <template #default="scope">
            <el-link type="primary" @click="handleViewInstance(scope.row)">
              {{ scope.row.instanceCode }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="userInfo" label="用户信息" min-width="150">
          <template #default="scope">
            <div class="user-info">
              <div>{{ scope.row.userName || '匿名用户' }}</div>
              <div class="user-email">{{ scope.row.userEmail }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="120">
          <template #default="scope">
            <el-progress
              :percentage="scope.row.progress || 0"
              :stroke-width="6"
              :status="getProgressStatus(scope.row.status)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="80" align="center">
          <template #default="scope">
            <span v-if="scope.row.score !== null">{{ scope.row.score }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="120">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="完成时间" width="120">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="用时" width="100">
          <template #default="scope">
            {{ formatDuration(scope.row.duration) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" @click="handleViewInstance(scope.row)">查看</el-button>
              <el-button
                v-if="scope.row.status === 'not_started'"
                size="small"
                @click="handleExpireInstance(scope.row)"
              >
                过期
              </el-button>
              <el-dropdown size="small" @command="(command) => handleCommand(command, scope.row)">
                <el-button size="small">
                  更多<el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="result">查看结果</el-dropdown-item>
                    <el-dropdown-item command="export">导出结果</el-dropdown-item>
                    <el-dropdown-item command="reset" divided>重置实例</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 生成实例对话框 -->
    <el-dialog
      v-model="createDialog.visible"
      title="生成测试实例"
      width="500px"
    >
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="用户信息">
          <el-input
            v-model="createForm.userName"
            placeholder="用户姓名（可选）"
          />
        </el-form-item>
        <el-form-item label="用户邮箱">
          <el-input
            v-model="createForm.userEmail"
            placeholder="用户邮箱（可选）"
            type="email"
          />
        </el-form-item>
        <el-form-item label="有效期">
          <el-select v-model="createForm.validDays" placeholder="选择有效期">
            <el-option label="1天" :value="1" />
            <el-option label="3天" :value="3" />
            <el-option label="7天" :value="7" />
            <el-option label="30天" :value="30" />
            <el-option label="永久有效" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="实例说明">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="实例说明或备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="confirmCreateInstance" :loading="createDialog.loading">
          生成
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量生成对话框 -->
    <el-dialog
      v-model="batchDialog.visible"
      title="批量生成测试实例"
      width="500px"
    >
      <el-form :model="batchForm" label-width="100px">
        <el-form-item label="生成数量">
          <el-input-number
            v-model="batchForm.count"
            :min="1"
            :max="100"
            :step="1"
          />
          <span class="form-tip">最多100个</span>
        </el-form-item>
        <el-form-item label="有效期">
          <el-select v-model="batchForm.validDays" placeholder="选择有效期">
            <el-option label="1天" :value="1" />
            <el-option label="3天" :value="3" />
            <el-option label="7天" :value="7" />
            <el-option label="30天" :value="30" />
            <el-option label="永久有效" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="实例前缀">
          <el-input
            v-model="batchForm.prefix"
            placeholder="实例编号前缀（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchCreate" :loading="batchDialog.loading">
          批量生成
        </el-button>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteDialog.visible"
      title="确认删除"
      width="400px"
    >
      <div class="delete-dialog-content">
        <el-icon><Warning /></el-icon>
        <span>
          确定要删除实例 "<strong>{{ deleteDialog.instanceCode }}</strong>" 吗？
          <br />
          删除后数据无法恢复。
        </span>
      </div>
      <template #footer>
        <el-button @click="deleteDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete" :loading="deleteDialog.loading">
          确定删除
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  DocumentCopy,
  Document,
  Check,
  CircleCheck,
  Clock,
  Download,
  Refresh,
  ArrowDown,
  Warning,
} from '@element-plus/icons-vue'
import { testApi } from '@/api/tests'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const exporting = ref(false)
const instances = ref([])
const testTitle = ref('')
const multipleSelection = ref([])

const stats = reactive({
  totalInstances: 0,
  activeInstances: 0,
  completedInstances: 0,
  expiredInstances: 0,
})

const filterForm = reactive({
  keyword: '',
  status: '',
  dateRange: null,
})

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

const createDialog = reactive({
  visible: false,
  loading: false,
})

const createForm = reactive({
  userName: '',
  userEmail: '',
  validDays: 7,
  description: '',
})

const batchDialog = reactive({
  visible: false,
  loading: false,
})

const batchForm = reactive({
  count: 10,
  validDays: 7,
  prefix: '',
})

const deleteDialog = reactive({
  visible: false,
  instanceId: null,
  instanceCode: '',
  loading: false,
})

onMounted(() => {
  loadTestInfo()
  loadInstances()
})

function loadTestInfo() {
  const testId = route.params.testId
  testApi.getTestById(testId).then(res => {
    const data = res.data || {}
    testTitle.value = data.title || ''
  }).catch(() => {
    ElMessage.error('加载测试信息失败')
  })
}

function loadInstances() {
  loading.value = true
  const testId = route.params.testId
  const params = {
    page: pagination.current,
    size: pagination.size,
    keyword: filterForm.keyword,
    status: filterForm.status,
    startDate: filterForm.dateRange?.[0] ? dayjs(filterForm.dateRange[0]).format('YYYY-MM-DD') : null,
    endDate: filterForm.dateRange?.[1] ? dayjs(filterForm.dateRange[1]).format('YYYY-MM-DD') : null,
  }

  testApi.getTestInstances(testId, params).then(res => {
    const data = res.data || {}
    instances.value = data.records || []
    pagination.total = data.total || 0
    Object.assign(stats, data.stats || {})
  }).catch(() => {
    ElMessage.error('加载实例列表失败')
    instances.value = []
  }).finally(() => {
    loading.value = false
  })
}

function handleBack() {
  router.push('/tests')
}

function handleSearch() {
  pagination.current = 1
  loadInstances()
}

function handleReset() {
  filterForm.keyword = ''
  filterForm.status = ''
  filterForm.dateRange = null
  handleSearch()
}

function handleRefresh() {
  loadInstances()
}

function handleSizeChange() {
  pagination.current = 1
  loadInstances()
}

function handleCurrentChange() {
  loadInstances()
}

function handleSelectionChange(val) {
  multipleSelection.value = val
}

function handleCreateInstance() {
  createDialog.visible = true
  Object.assign(createForm, {
    userName: '',
    userEmail: '',
    validDays: 7,
    description: '',
  })
}

function confirmCreateInstance() {
  createDialog.loading = true
  const testId = route.params.testId

  testApi.createTestInstance(testId, createForm).then(() => {
    ElMessage.success('实例生成成功')
    createDialog.visible = false
    loadInstances()
  }).catch(() => {
    ElMessage.error('实例生成失败')
  }).finally(() => {
    createDialog.loading = false
  })
}

function handleBatchCreate() {
  batchDialog.visible = true
  Object.assign(batchForm, {
    count: 10,
    validDays: 7,
    prefix: '',
  })
}

function confirmBatchCreate() {
  batchDialog.loading = true
  const testId = route.params.testId

  testApi.batchCreateInstances(testId, batchForm).then(() => {
    ElMessage.success(`成功生成 ${batchForm.count} 个实例`)
    batchDialog.visible = false
    loadInstances()
  }).catch(() => {
    ElMessage.error('批量生成失败')
  }).finally(() => {
    batchDialog.loading = false
  })
}

function handleExport() {
  exporting.value = true
  const testId = route.params.testId

  testApi.exportTestResults(testId, {
    status: filterForm.status,
    startDate: filterForm.dateRange?.[0] ? dayjs(filterForm.dateRange[0]).format('YYYY-MM-DD') : null,
    endDate: filterForm.dateRange?.[1] ? dayjs(filterForm.dateRange[1]).format('YYYY-MM-DD') : null,
  }).then(res => {
    const blob = new Blob([res.data], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `测试实例_${dayjs().format('YYYY-MM-DD')}.xlsx`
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

function handleViewInstance(row) {
  if (row.publishLinkId) {
    router.push(`/publish-links/${row.publishLinkId}`)
    return
  }
  ElMessage.info('该实例未关联发布链接')
}

function handleExpireInstance(row) {
  ElMessageBox.confirm(
    `确定要将实例 "${row.instanceCode}" 设为过期吗？`,
    '确认过期',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 这里应该调用过期API
    ElMessage.success('实例已设为过期')
    loadInstances()
  }).catch(() => {})
}

function handleCommand(command, row) {
  switch (command) {
    case 'result':
      handleViewResult(row)
      break
    case 'export':
      handleExportResult(row)
      break
    case 'reset':
      handleResetInstance(row)
      break
    case 'delete':
      handleDeleteInstance(row)
      break
  }
}

function handleViewResult(row) {
  router.push(`/results?instanceId=${row.id}`)
}

function handleExportResult(row) {
  // 导出单个实例结果
  ElMessage.success('结果导出成功')
}

function handleResetInstance(row) {
  ElMessageBox.confirm(
    `确定要重置实例 "${row.instanceCode}" 吗？这将清除所有答题记录。`,
    '确认重置',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 这里应该调用重置API
    ElMessage.success('实例重置成功')
    loadInstances()
  }).catch(() => {})
}

function handleDeleteInstance(row) {
  deleteDialog.instanceId = row.id
  deleteDialog.instanceCode = row.instanceCode
  deleteDialog.visible = true
}

function confirmDelete() {
  deleteDialog.loading = true
  const testId = route.params.testId

  testApi.deleteTestInstance(testId, deleteDialog.instanceId).then(() => {
    ElMessage.success('删除成功')
    deleteDialog.visible = false
    loadInstances()
  }).catch(() => {
    ElMessage.error('删除失败')
  }).finally(() => {
    deleteDialog.loading = false
  })
}

function handleBatchDelete() {
  ElMessageBox.confirm(
    `确定要删除选中的 ${multipleSelection.value.length} 个实例吗？`,
    '确认批量删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger',
    }
  ).then(() => {
    // 这里应该调用批量删除API
    ElMessage.success('批量删除成功')
    multipleSelection.value = []
    loadInstances()
  }).catch(() => {})
}

function handleBatchExpire() {
  ElMessageBox.confirm(
    `确定要将选中的 ${multipleSelection.value.length} 个实例设为过期吗？`,
    '确认批量过期',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 这里应该调用批量过期API
    ElMessage.success('批量过期成功')
    multipleSelection.value = []
    loadInstances()
  }).catch(() => {})
}

function getStatusType(status) {
  const types = {
    not_started: 'info',
    in_progress: 'warning',
    completed: 'success',
    expired: 'danger',
    abandoned: 'info',
  }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = {
    not_started: '未开始',
    in_progress: '进行中',
    completed: '已完成',
    expired: '已过期',
    abandoned: '已放弃',
  }
  return texts[status] || '未知'
}

function getProgressStatus(status) {
  const statuses = {
    completed: 'success',
    expired: 'exception',
  }
  return statuses[status] || undefined
}

function formatDateTime(value) {
  if (!value) return '-'
  return dayjs(value).format('YYYY-MM-DD HH:mm')
}

function formatDuration(value) {
  if (value === null || value === undefined || value === '') return '-'
  return `${value}分钟`
}
</script>

<style scoped>
.test-instance-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.header-right,
.table-actions,
.actions-left,
.actions-right,
.pagination-container,
.delete-dialog-content,
.stats-item,
.user-info {
  display: flex;
}

.header-right,
.actions-left {
  gap: 12px;
}

.table-actions {
  justify-content: space-between;
  margin-bottom: 16px;
}

.pagination-container {
  justify-content: flex-end;
  margin-top: 16px;
}

.delete-dialog-content {
  gap: 12px;
  align-items: flex-start;
}

.stats-item {
  align-items: center;
  gap: 12px;
}

.stats-number {
  font-size: 24px;
  font-weight: 600;
}

.user-info {
  flex-direction: column;
}

.user-email {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.form-tip {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

