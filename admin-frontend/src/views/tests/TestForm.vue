<template>
  <div class="test-form">
    <div class="page-header">
      <div class="header-left">
        <h2>{{ isViewMode ? '查看测试' : isEditMode ? '编辑测试' : '新建测试' }}</h2>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/tests' }">测试管理</el-breadcrumb-item>
          <el-breadcrumb-item>{{ isViewMode ? '查看' : isEditMode ? '编辑' : '新建' }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-button @click="handleBack">返回</el-button>
        <el-button v-if="!isViewMode" type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEditMode ? '更新' : '创建' }}
        </el-button>
      </div>
    </div>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        :disabled="isViewMode"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="测试名称" prop="name">
              <el-input
                v-model="form.name"
                placeholder="请输入测试名称"
                maxlength="100"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="测试描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="4"
                placeholder="请输入测试描述"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="测试分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择测试分类" style="width: 100%">
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="测试类型" prop="type">
              <el-radio-group v-model="form.type">
                <el-radio value="MBTI">MBTI性格测试</el-radio>
                <el-radio value="PERSONALITY">性格测试</el-radio>
                <el-radio value="CAREER">职业测试</el-radio>
                <el-radio value="KNOWLEDGE">知识测试</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="测试模板" prop="templateId" v-if="!isEditMode && !isViewMode">
              <el-select v-model="form.templateId" placeholder="选择模板（可选）" style="width: 100%">
                <el-option label="空白模板" :value="null" />
                <el-option
                  v-for="template in templates"
                  :key="template.id"
                  :label="template.name"
                  :value="template.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="答题时间限制" prop="timeLimit">
              <el-input-number
                v-model="form.timeLimit"
                :min="0"
                :max="180"
                :step="5"
                placeholder="单位：分钟"
              />
              <span class="form-tip">0 表示不限制</span>
            </el-form-item>

            <el-form-item label="题目随机排序">
              <el-switch v-model="form.randomizeQuestions" />
              <span class="form-tip">开启后题目将以随机顺序显示</span>
            </el-form-item>

            <el-form-item label="选项随机排序">
              <el-switch v-model="form.randomizeOptions" />
              <span class="form-tip">开启后选项将以随机顺序显示</span>
            </el-form-item>

            <el-form-item label="允许重复答题">
              <el-switch v-model="form.allowRetake" />
              <span class="form-tip">开启后用户可以重复答题</span>
            </el-form-item>

            <el-form-item label="显示正确答案">
              <el-switch v-model="form.showCorrectAnswers" />
              <span class="form-tip">答题结束后显示正确答案</span>
            </el-form-item>

            <el-form-item label="即时显示结果">
              <el-switch v-model="form.showResultsImmediately" />
              <span class="form-tip">答题结束后立即显示结果</span>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="测试封面">
              <el-upload
                class="cover-uploader"
                action="#"
                :show-file-list="false"
                :before-upload="beforeCoverUpload"
                :http-request="handleCoverUpload"
              >
                <img v-if="form.coverImage" :src="form.coverImage" class="cover" />
                <div v-else class="cover-uploader-icon">
                  <el-icon><Plus /></el-icon>
                  <span>上传封面</span>
                </div>
              </el-upload>
              <div class="form-tip">建议尺寸：800x400px，支持 JPG、PNG 格式</div>
            </el-form-item>

            <el-form-item label="测试状态">
              <el-tag :type="getStatusType(form.status)">
                {{ getStatusText(form.status) }}
              </el-tag>
            </el-form-item>

            <el-form-item label="创建时间">
              <span v-if="form.createdAt">{{ formatDateTime(form.createdAt) }}</span>
              <span v-else>-</span>
            </el-form-item>

            <el-form-item label="更新时间">
              <span v-if="form.updatedAt">{{ formatDateTime(form.updatedAt) }}</span>
              <span v-else>-</span>
            </el-form-item>

            <el-form-item label="参与人数">
              <span>{{ form.participants || 0 }}</span>
            </el-form-item>

            <el-form-item label="完成率">
              <span>{{ (form.completionRate || 0).toFixed(1) }}%</span>
            </el-form-item>

            <el-form-item label="平均分">
              <span v-if="form.averageScore !== null">{{ form.averageScore.toFixed(1) }}</span>
              <span v-else>-</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">高级设置</el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="及格分数">
              <el-input-number
                v-model="form.passingScore"
                :min="0"
                :max="100"
                :step="5"
              />
              <span class="form-tip">达到此分数视为及格</span>
            </el-form-item>

            <el-form-item label="最大答题次数">
              <el-input-number
                v-model="form.maxAttempts"
                :min="1"
                :max="10"
              />
              <span class="form-tip">每个用户的最大答题次数</span>
            </el-form-item>

            <el-form-item label="结果分享">
              <el-switch v-model="form.allowShare" />
              <span class="form-tip">允许用户分享测试结果</span>
            </el-form-item>

            <el-form-item label="收集用户信息">
              <el-switch v-model="form.collectUserInfo" />
              <span class="form-tip">答题前需要填写基本信息</span>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="测试密码">
              <el-input
                v-model="form.password"
                placeholder="可选，留空表示不需要密码"
                maxlength="20"
                show-password
              />
              <span class="form-tip">设置后答题需要输入密码</span>
            </el-form-item>

            <el-form-item label="开始时间">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="可选，留空表示立即开始"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="结束时间">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="可选，留空表示不限制"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="IP限制">
              <el-input
                v-model="form.ipLimit"
                placeholder="每个IP的最大答题次数"
                type="number"
                :min="1"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <div class="form-actions" v-if="!isViewMode">
      <el-button @click="handleBack">取消</el-button>
      <el-button @click="handleSaveDraft" :loading="submitting">保存草稿</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEditMode ? '更新测试' : '创建测试' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { testApi } from '@/api/tests'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])
const templates = ref([])

const form = reactive({
  id: null,
  name: '',
  description: '',
  categoryId: null,
  type: 'MBTI',
  templateId: null,
  timeLimit: 30,
  randomizeQuestions: false,
  randomizeOptions: false,
  allowRetake: true,
  showCorrectAnswers: true,
  showResultsImmediately: true,
  coverImage: '',
  status: 'DRAFT',
  createdAt: null,
  updatedAt: null,
  participants: 0,
  completionRate: 0,
  averageScore: null,
  passingScore: 60,
  maxAttempts: 3,
  allowShare: true,
  collectUserInfo: false,
  password: '',
  startTime: null,
  endTime: null,
  ipLimit: 5,
})

const rules = {
  name: [
    { required: true, message: '请输入测试名称', trigger: 'blur' },
    { min: 2, max: 100, message: '名称长度在 2 到 100 个字符', trigger: 'blur' },
  ],
  description: [
    { required: true, message: '请输入测试描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' },
  ],
  categoryId: [
    { required: true, message: '请选择测试分类', trigger: 'change' },
  ],
  type: [
    { required: true, message: '请选择测试类型', trigger: 'change' },
  ],
}

const isEditMode = computed(() => {
  return route.query.id && route.query.mode !== 'view'
})

const isViewMode = computed(() => {
  return route.query.mode === 'view'
})

onMounted(() => {
  loadCategories()
  loadTemplates()
  if (route.query.id) {
    loadTestDetail(route.query.id)
  }
})

function loadCategories() {
  testApi.getTestCategories().then(res => {
    // API返回的是 { data: [...] }，直接使用 res.data
    categories.value = res.data || []
  }).catch(err => {
    console.error('加载分类失败:', err)
    categories.value = []
  })
}

function loadTemplates() {
  testApi.getTestTemplates().then(res => {
    templates.value = res.data || []
  }).catch(() => {
    templates.value = []
  })
}

function loadTestDetail(id) {
  testApi.getTestById(id).then(res => {
    const data = res.data || {}
    Object.assign(form, data)
  }).catch(() => {
    ElMessage.error('加载测试详情失败')
    router.push('/tests')
  })
}

function handleBack() {
  router.push('/tests')
}

function handleSubmit() {
  formRef.value?.validate((valid) => {
    if (valid) {
      submitForm('published')
    }
  })
}

function handleSaveDraft() {
  formRef.value?.validate((valid) => {
    if (valid) {
      submitForm('draft')
    }
  })
}

function submitForm(status) {
  submitting.value = true
  // 确保状态是大写枚举值
  const normalizedStatus = status.toUpperCase()
  const submitForm = { ...form, status: normalizedStatus }

  // 清理不需要的字段
  delete submitForm.participants
  delete submitForm.completionRate
  delete submitForm.averageScore
  delete submitForm.createdAt
  delete submitForm.updatedAt

  const apiCall = isEditMode.value
    ? testApi.updateTest(form.id, submitForm)
    : testApi.createTest(submitForm)

  apiCall.then(() => {
    ElMessage.success(isEditMode.value ? '更新成功' : '创建成功')
    router.push('/tests')
  }).catch(err => {
    ElMessage.error(isEditMode.value ? '更新失败' : '创建失败')
  }).finally(() => {
    submitting.value = false
  })
}

function beforeCoverUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }

  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  return true
}

function handleCoverUpload(options) {
  // 这里应该实现真实的文件上传
  // 现在模拟上传成功
  const reader = new FileReader()
  reader.onload = (e) => {
    form.coverImage = e.target.result
    ElMessage.success('上传成功')
  }
  reader.readAsDataURL(options.file)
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

function formatDateTime(dateString) {
  return dayjs(dateString).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped>
.test-form {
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
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.cover-uploader {
  width: 100%;
  height: 200px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-uploader-icon {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 14px;
}

.cover-uploader-icon .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.cover {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
}
</style>