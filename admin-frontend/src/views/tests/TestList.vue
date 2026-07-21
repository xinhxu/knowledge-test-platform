<template>
  <div class="test-list">
    <div class="page-header">
      <div class="header-left">
        <h2>测试发布</h2>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>测试发布</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-button @click="handleCreate">
          <el-icon><Plus /></el-icon>
          维护测试定义
        </el-button>
      </div>
    </div>

    <el-alert
      class="publish-alert"
      title="发布已有测试"
      type="success"
      :closable="false"
    >
      <template #default>
        直接在下方测试列表中选择已有测试并点击“去发布”即可生成用户访问链接；右上角“维护测试定义”仅用于新增或编辑测试内容，不是发布入口。
      </template>
    </el-alert>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form" @submit.prevent>
        <el-form-item label="搜索">
          <el-input
            v-model="filterForm.keyword"
            placeholder="搜索测试名称"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="filterForm.type" placeholder="全部类型" clearable @change="handleSearch">
            <el-option label="全部" value="" />
            <el-option label="MBTI" value="MBTI" />
            <el-option label="性格测试" value="PERSONALITY" />
            <el-option label="职业测试" value="CAREER" />
            <el-option label="知识测试" value="KNOWLEDGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="全部" value="" />
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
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
        </div>
        <div class="actions-right">
          <el-button-group>
            <el-button
              :type="viewMode === 'table' ? 'primary' : 'default'"
              @click="viewMode = 'table'"
            >
              <el-icon><List /></el-icon>
            </el-button>
            <el-button
              :type="viewMode === 'card' ? 'primary' : 'default'"
              @click="viewMode = 'card'"
            >
              <el-icon><Grid /></el-icon>
            </el-button>
          </el-button-group>
          <el-button @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>
      </div>

      <!-- 表格视图 -->
      <el-table
        v-if="viewMode === 'table'"
        v-loading="loading"
        :data="tests"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="测试名称" min-width="220">
          <template #default="scope">
            <div class="test-title">
              <el-link type="primary" @click="handleView(scope.row)">
                {{ scope.row.name }}
              </el-link>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="140">
          <template #default="scope">
            <el-tag size="small">{{ getTypeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionCount" label="题目数" width="100" align="center" />
        <el-table-column prop="duration" label="时长(分钟)" width="110" align="center" />
        <el-table-column prop="createdAt" label="创建时间" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" type="primary" @click="handleManagePublishLinks(scope.row)">去发布</el-button>
              <el-button size="small" @click="handleView(scope.row)">查看</el-button>
              <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-dropdown size="small" @command="(command) => handleCommand(command, scope.row)">
                <el-button size="small">
                  更多<el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="copy">复制</el-dropdown-item>
                    <el-dropdown-item command="publishLinks" divided>发布链接</el-dropdown-item>
                    <el-dropdown-item command="instances">管理实例</el-dropdown-item>
                    <el-dropdown-item command="results">查看结果</el-dropdown-item>
                    <el-dropdown-item command="stats">统计数据</el-dropdown-item>
                    <el-dropdown-item
                      :command="scope.row.status === 'PUBLISHED' ? 'unpublish' : 'publish'"
                      divided
                    >
                      {{ scope.row.status === 'PUBLISHED' ? '归档' : '发布' }}
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 卡片视图 -->
      <div v-if="viewMode === 'card'" v-loading="loading" class="card-view">
        <el-row :gutter="20">
          <el-col
            v-for="test in tests"
            :key="test.id"
            :span="6"
            class="card-col"
          >
            <el-card class="test-card" :body-style="{ padding: '16px' }">
              <div class="test-card-header">
                <div class="test-card-title">
                  <el-link type="primary" @click="handleView(test)">
                    {{ test.name }}
                  </el-link>
                </div>
                <el-dropdown @command="(command) => handleCommand(command, test)">
                  <el-icon><More /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="view">查看</el-dropdown-item>
                      <el-dropdown-item command="edit">编辑</el-dropdown-item>
                      <el-dropdown-item command="copy">复制</el-dropdown-item>
                      <el-dropdown-item command="publishLinks" divided>发布链接</el-dropdown-item>
                      <el-dropdown-item command="instances">管理实例</el-dropdown-item>
                      <el-dropdown-item command="results">查看结果</el-dropdown-item>
                      <el-dropdown-item command="stats">统计数据</el-dropdown-item>
                      <el-dropdown-item
                        :command="test.status === 'PUBLISHED' ? 'unpublish' : 'publish'"
                        divided
                      >
                        {{ test.status === 'PUBLISHED' ? '归档' : '发布' }}
                      </el-dropdown-item>
                      <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="test-card-content">
                <div class="test-card-info">
                  <span class="label">类型：</span>
                  <el-tag size="small">{{ getTypeText(test.type) }}</el-tag>
                </div>
                <div class="test-card-info">
                  <span class="label">状态：</span>
                  <el-tag :type="getStatusType(test.status)" size="small">
                    {{ getStatusText(test.status) }}
                  </el-tag>
                </div>
                <div class="test-card-info">
                  <span class="label">题目数：</span>
                  <span>{{ test.questionCount || 0 }}</span>
                </div>
                <div class="test-card-info">
                  <span class="label">时长：</span>
                  <span>{{ test.duration || 0 }} 分钟</span>
                </div>
              </div>
              <div class="test-card-footer">
                <span class="create-time">{{ formatDate(test.createdAt) }}</span>
                <div class="test-card-actions">
                  <el-button size="small" type="success" @click="handleManagePublishLinks(test)">去发布</el-button>
                  <el-button size="small" @click="handleEdit(test)">编辑</el-button>
                  <el-button size="small" type="primary" @click="handleView(test)">查看</el-button>
                </div>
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

    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteDialog.visible"
      title="确认删除"
      width="400px"
    >
      <div class="delete-dialog-content">
        <el-icon><Warning /></el-icon>
        <span>
          确定要删除测试 "<strong>{{ deleteDialog.testTitle }}</strong>" 吗？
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

    <!-- 批量操作确认对话框 -->
    <el-dialog
      v-model="batchDialog.visible"
      title="确认批量删除"
      width="400px"
    >
      <div class="delete-dialog-content">
        <el-icon><Warning /></el-icon>
        <span>
          确定要删除选中的 {{ multipleSelection.length }} 个测试吗？
          <br />
          删除后数据无法恢复。
        </span>
      </div>
      <template #footer>
        <el-button @click="batchDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmBatchDelete" :loading="batchDialog.loading">
          确定删除
        </el-button>
      </template>
    </el-dialog>

    <PublishLinkDialog
      v-model="publishLinkDialog.visible"
      :test-id="publishLinkDialog.testId"
      :test-name="publishLinkDialog.testName"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  List,
  Grid,
  Refresh,
  ArrowDown,
  More,
  Warning,
} from '@element-plus/icons-vue'
import { testApi } from '@/api/tests'
import PublishLinkDialog from './PublishLinkDialog.vue'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const tests = ref([])
const multipleSelection = ref([])
const viewMode = ref('table')

const filterForm = reactive({
  keyword: '',
  type: '',
  status: '',
})

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

const deleteDialog = reactive({
  visible: false,
  testId: null,
  testTitle: '',
  loading: false,
})

const batchDialog = reactive({
  visible: false,
  loading: false,
})

const publishLinkDialog = reactive({
  visible: false,
  testId: null,
  testName: '',
})

onMounted(() => {
  loadTests()
})

function loadTests() {
  loading.value = true
  const params = {
    page: pagination.current,
    size: pagination.size,
    name: filterForm.keyword,
    type: filterForm.type,
    status: filterForm.status,
  }

  testApi.getTests(params).then(res => {
    const data = res || {}
    tests.value = data.records || []
    pagination.total = data.total || 0
  }).catch(() => {
    ElMessage.error('加载测试列表失败')
    tests.value = []
    pagination.total = 0
  }).finally(() => {
    loading.value = false
  })
}

function handleSearch() {
  pagination.current = 1
  loadTests()
}

function handleReset() {
  filterForm.keyword = ''
  filterForm.type = ''
  filterForm.status = ''
  handleSearch()
}

function handleRefresh() {
  loadTests()
}

function handleSizeChange() {
  pagination.current = 1
  loadTests()
}

function handleCurrentChange() {
  loadTests()
}

function handleSelectionChange(val) {
  multipleSelection.value = val
}

function handleCreate() {
  router.push('/tests/form')
}

function handleView(row) {
  router.push(`/tests/form?id=${row.id}&mode=view`)
}

function handleEdit(row) {
  router.push(`/tests/form?id=${row.id}`)
}

function handleCommand(command, row) {
  switch (command) {
    case 'view':
      handleView(row)
      break
    case 'edit':
      handleEdit(row)
      break
    case 'copy':
      handleCopy(row)
      break
    case 'publishLinks':
      handleManagePublishLinks(row)
      break
    case 'instances':
      handleManageInstances(row)
      break
    case 'results':
      handleViewResults(row)
      break
    case 'stats':
      handleViewStats(row)
      break
    case 'publish':
      handlePublish(row)
      break
    case 'unpublish':
      handleUnpublish(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

function handleCopy(row) {
  ElMessageBox.confirm(
    `确定要复制测试 "${row.name}" 吗？`,
    '确认复制',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(() => {
    testApi.copyTest(row.id).then(() => {
      ElMessage.success('复制成功')
      loadTests()
    }).catch(() => {
      ElMessage.error('复制失败')
    })
  }).catch(() => {})
}

function handleManagePublishLinks(row) {
  publishLinkDialog.testId = row.id
  publishLinkDialog.testName = row.name
  publishLinkDialog.visible = true
}

function handleManageInstances(row) {
  router.push(`/tests/${row.id}/instances`)
}

function handleViewResults(row) {
  router.push(`/results?testId=${row.id}`)
}

function handleViewStats(row) {
  router.push(`/statistics?testId=${row.id}`)
}

function handlePublish(row) {
  ElMessageBox.confirm(
    `确定要发布测试 "${row.name}" 吗？`,
    '确认发布',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(() => {
    testApi.publishTest(row.id).then(() => {
      ElMessage.success('发布成功')
      loadTests()
    }).catch(() => {
      ElMessage.error('发布失败')
    })
  }).catch(() => {})
}

function handleUnpublish(row) {
  ElMessageBox.confirm(
    `确定要归档测试 "${row.name}" 吗？`,
    '确认归档',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    testApi.unpublishTest(row.id).then(() => {
      ElMessage.success('归档成功')
      loadTests()
    }).catch(() => {
      ElMessage.error('归档失败')
    })
  }).catch(() => {})
}

function handleDelete(row) {
  deleteDialog.testId = row.id
  deleteDialog.testTitle = row.name
  deleteDialog.visible = true
}

function confirmDelete() {
  deleteDialog.loading = true
  testApi.deleteTest(deleteDialog.testId).then(() => {
    ElMessage.success('删除成功')
    deleteDialog.visible = false
    loadTests()
  }).catch(() => {
    ElMessage.error('删除失败')
  }).finally(() => {
    deleteDialog.loading = false
  })
}

function handleBatchDelete() {
  batchDialog.visible = true
}

function confirmBatchDelete() {
  batchDialog.loading = true
  const ids = multipleSelection.value.map(item => item.id)

  Promise.all(ids.map(id => testApi.deleteTest(id))).then(() => {
    ElMessage.success('批量删除成功')
    batchDialog.visible = false
    multipleSelection.value = []
    loadTests()
  }).catch(() => {
    ElMessage.error('批量删除失败')
  }).finally(() => {
    batchDialog.loading = false
  })
}

function getStatusType(status) {
  const types = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    ARCHIVED: 'warning',
  }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    ARCHIVED: '已归档',
  }
  return texts[status] || '未知'
}

function getTypeText(type) {
  const texts = {
    MBTI: 'MBTI',
    PERSONALITY: '性格测试',
    CAREER: '职业测试',
    KNOWLEDGE: '知识测试',
  }
  return texts[type] || type || '-'
}

function formatDate(dateString) {
  if (!dateString) return '-'
  return dayjs(dateString).format('YYYY-MM-DD')
}
</script>

<style scoped>
.test-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-left h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.header-right {
  margin-top: 8px;
}

.publish-alert {
  margin-bottom: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.table-card {
  margin-bottom: 20px;
}

.table-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}

.actions-left {
  display: flex;
  align-items: center;
}

.actions-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.test-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-view {
  margin-bottom: 20px;
}

.card-col {
  margin-bottom: 20px;
}

.test-card {
  height: 200px;
  transition: all 0.3s;
}

.test-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.test-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.test-card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  flex: 1;
}

.test-card-content {
  margin-bottom: 12px;
}

.test-card-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-size: 14px;
}

.test-card-info .label {
  color: #909399;
}

.test-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.create-time {
  font-size: 12px;
  color: #909399;
}

.test-card-actions {
  display: flex;
  gap: 4px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.delete-dialog-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  font-size: 14px;
  line-height: 1.5;
}

.delete-dialog-content .el-icon {
  font-size: 24px;
  color: #e6a23c;
  margin-top: 2px;
}

.delete-dialog-content strong {
  color: #f56c6c;
}
</style>