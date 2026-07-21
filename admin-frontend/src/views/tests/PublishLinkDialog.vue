<template>
  <el-dialog
    v-model="visible"
    :title="`发布链接管理 - ${testName}`"
    width="700px"
    @open="loadLinks"
  >
    <div class="publish-links-manager">
      <div class="manager-header" v-if="links.length > 0">
        <el-alert type="info" :closable="false" show-icon>
          <template #title>
            用户访问链接格式：<code>{{ baseUrl }}/link/&lt;linkCode&gt;</code>
          </template>
        </el-alert>
      </div>

      <div v-if="links.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无发布链接，请创建一个" />
      </div>

      <el-table v-else v-loading="loading" :data="links" style="width: 100%" max-height="400">
        <el-table-column label="链接码" min-width="140">
          <template #default="scope">
            <el-tag>{{ scope.row.linkCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="statusType(scope.row.status)" size="small">
              {{ statusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="打开次数" width="100" align="center">
          <template #default="scope">
            {{ scope.row.openCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="完成次数" width="100" align="center">
          <template #default="scope">
            {{ scope.row.completedCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="copyLink(scope.row)">
              复制链接
            </el-button>
            <el-button
              v-if="scope.row.status !== 'CLOSED'"
              size="small"
              type="danger"
              plain
              @click="handleClose(scope.row)"
            >
              关闭
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
      <el-button type="primary" @click="handleCreate" :loading="creating">
        生成新链接
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { testApi } from '@/api/tests'
import dayjs from 'dayjs'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  testId: { type: Number, default: null },
  testName: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
})

const links = ref([])
const loading = ref(false)
const creating = ref(false)

// 用户端地址（开发环境用 5174，生产环境同域）
const baseUrl = computed(() => {
  const origin = window.location.origin
  // 开发环境：admin 在 5173，user 在 5174
  if (origin.includes(':5173')) {
    return origin.replace(':5173', ':5174')
  }
  return origin
})

function loadLinks() {
  if (!props.testId) return
  loading.value = true
  testApi.getPublishLinks(props.testId).then(res => {
    const data = res || {}
    links.value = Array.isArray(data) ? data : (data.records || [])
  }).catch(() => {
    ElMessage.error('加载发布链接失败')
  }).finally(() => {
    loading.value = false
  })
}

function handleCreate() {
  creating.value = true
  testApi.createPublishLink(props.testId).then(res => {
    const link = res || {}
    ElMessage.success('发布链接创建成功')
    loadLinks()
    copyToClipboard(`${baseUrl.value}/link/${link.linkCode}`)
  }).catch(() => {
    ElMessage.error('创建发布链接失败')
  }).finally(() => {
    creating.value = false
  })
}

function copyLink(row) {
  const url = `${baseUrl.value}/link/${row.linkCode}`
  copyToClipboard(url)
}

function copyToClipboard(url) {
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success(`链接已复制：${url}`)
  }).catch(() => {
    ElMessage.info(`链接：${url}`)
  })
}

function handleClose(row) {
  ElMessageBox.confirm(
    `确定要关闭链接「${row.linkCode}」吗？关闭后用户将无法通过此链接访问。`,
    '确认关闭',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(() => {
    testApi.closePublishLink(row.id).then(() => {
      ElMessage.success('链接已关闭')
      loadLinks()
    }).catch(() => {
      ElMessage.error('关闭失败')
    })
  }).catch(() => {})
}

function statusType(status) {
  return { ACTIVE: 'success', OPENED: 'warning', CLOSED: 'info' }[status] || 'info'
}

function statusText(status) {
  return { ACTIVE: '活跃', OPENED: '已打开', CLOSED: '已关闭' }[status] || status
}

function formatDate(dateString) {
  if (!dateString) return '-'
  return dayjs(dateString).format('YYYY-MM-DD')
}
</script>

<style scoped>
.publish-links-manager {
  min-height: 100px;
}

.manager-header {
  margin-bottom: 16px;
}

.manager-header code {
  font-weight: 600;
  color: #e6a23c;
}

.empty-state {
  padding: 20px 0;
}
</style>