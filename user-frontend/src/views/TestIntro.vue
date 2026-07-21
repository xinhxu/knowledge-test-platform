<template>
  <div class="test-intro" v-if="!initLoading">
    <div class="container">
      <div class="intro-card">
        <div class="header-section">
          <div class="test-icon">🧠</div>
          <h1 class="title">{{ testData.title || '知识测试' }}</h1>
          <p class="description">{{ testData.description || '欢迎参与本次测试。' }}</p>
        </div>

        <div class="test-info">
          <div class="info-card">
            <div class="info-icon">📝</div>
            <div class="info-content">
              <span class="label">题目数量</span>
              <span class="value">{{ testData.questionCount || '-' }}题</span>
            </div>
          </div>
          <div class="info-card">
            <div class="info-icon">⏱️</div>
            <div class="info-content">
              <span class="label">{{ testData.timeLimit ? `${testData.timeLimit} 分钟` : '不限时' }}</span>
              <span class="value">{{ hasPreviousResult ? '已完成' : '待开始' }}</span>
            </div>
          </div>
        </div>

        <div v-if="hasPreviousResult" class="previous-result-notice">
          <div class="notice-icon">✅</div>
          <div class="notice-content">
            <h4>你已完成本次测试</h4>
            <p v-if="latestResultType">上次结果：{{ latestResultType }}</p>
          </div>
          <button class="inline-action-btn primary" @click="viewPreviousResult">
            查看结果
          </button>
        </div>

        <div v-if="hasInProgressInstance && !hasPreviousResult" class="resume-notice">
          <div class="notice-icon">⏸️</div>
          <div class="notice-content">
            <h4>你有未完成的测试</h4>
            <p>是否继续上次的作答？</p>
          </div>
          <button class="inline-action-btn success" @click="resumeTest">
            继续答题
          </button>
        </div>

        <div class="notice">
          <h3>注意事项</h3>
          <div class="notice-list">
            <div class="notice-item">
              <span class="notice-icon-span">⚡</span>
              <span>请根据第一反应作答，无需过多思考</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon-span">✅</span>
              <span>所有题目都必须作答</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon-span">🎭</span>
              <span>答案无对错之分，请选择最符合您的选项</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon-span">🔄</span>
              <span>测试过程中请勿刷新页面</span>
            </div>
          </div>
        </div>

        <button class="start-btn" @click="startTest" :disabled="isLoading">
          <span v-if="isLoading" class="btn-spinner"></span>
          {{ isLoading ? '准备中...' : (hasPreviousResult ? '重新测试' : '开始测试') }}
        </button>
      </div>
    </div>
  </div>

  <div class="test-loading" v-else>
    <div class="loading-content">
      <div class="spinner"></div>
      <p v-if="initLoading !== false">正在加载测试信息...</p>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTestStore } from '../stores'
import { publishLinkApi } from '../api/publishLinks'
import { normalizeResult } from '../utils/resultNormalizer'

export default {
  name: 'TestIntro',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const testStore = useTestStore()
    const isLoading = ref(false)
    const initLoading = ref(true)
    const publishLink = ref(null)
    const latestInstance = ref(null)
    const latestResult = ref(null)

    const testData = computed(() => {
      const test = publishLink.value?.test || {}
      return {
        id: test.id || null,
        title: test.name || '知识测试',
        description: test.description || '欢迎参与本次测试。',
        questionCount: test.questionCount || test.questions?.length || 0,
        timeLimit: test.timeLimit || 0,
      }
    })

    const hasPreviousResult = computed(() => {
      return latestInstance.value?.status === 'COMPLETED' || !!latestResult.value
    })

    const hasInProgressInstance = computed(() => {
      return latestInstance.value && latestInstance.value.status === 'IN_PROGRESS'
    })

    const latestResultType = computed(() => {
      if (!latestResult.value) return ''
      return latestResult.value.mbtiType || ''
    })

    onMounted(async () => {
      const linkCode = route.params.linkCode
      if (!linkCode || linkCode === 'demo') {
        initLoading.value = false
        return
      }

      try {
        const linkData = await publishLinkApi.getPublishLink(linkCode)
        publishLink.value = linkData
        latestInstance.value = linkData.latestInstance || null
        latestResult.value = linkData.latestResult || null
        testStore.setPublishLink(linkCode, linkData.test)
      } catch (e) {
        console.error('加载链接信息失败:', e)
        publishLink.value = null
      } finally {
        initLoading.value = false
      }
    })

    const startTest = async () => {
      isLoading.value = true
      try {
        const linkCode = route.params.linkCode
        const instance = await publishLinkApi.start(linkCode)
        await testStore.startInstanceAsync(instance.id)
        router.push(`/link/${linkCode}/test/${instance.id}`)
      } catch (e) {
        console.error('开始测试失败:', e)
        alert('开始测试失败，请稍后重试')
      } finally {
        isLoading.value = false
      }
    }

    const viewPreviousResult = () => {
      if (!latestInstance.value || !latestResult.value) return
      const linkCode = route.params.linkCode
      testStore.setCompletedInstance(latestInstance.value.id, normalizeResult(latestResult.value, publishLink.value?.test, []))
      router.push(`/link/${linkCode}/result/${latestInstance.value.id}`)
    }

    const resumeTest = async () => {
      if (!latestInstance.value || !latestInstance.value.id) return
      const linkCode = route.params.linkCode
      await testStore.startInstanceAsync(latestInstance.value.id)
      router.push(`/link/${linkCode}/test/${latestInstance.value.id}`)
    }

    return {
      testData,
      isLoading,
      initLoading,
      hasPreviousResult,
      hasInProgressInstance,
      latestResultType,
      startTest,
      viewPreviousResult,
      resumeTest,
    }
  },
}
</script>

<style scoped>
.test-intro {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.container {
  width: 100%;
  max-width: 500px;
}

.intro-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  text-align: center;
  animation: fadeInUp 0.6s ease;
}

.header-section {
  margin-bottom: 30px;
}

.test-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: white;
  margin: 0 auto 20px;
  box-shadow: 0 8px 16px rgba(102, 126, 234, 0.3);
}

.title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.description {
  font-size: 16px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 30px;
}

.test-info {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 16px;
}

.info-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.info-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.value {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.previous-result-notice,
.resume-notice {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 12px;
  margin-bottom: 20px;
  text-align: left;
}

.resume-notice {
  background: #fffbeb;
  border-color: #fde68a;
}

.notice-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.notice-content {
  flex: 1;
}

.notice-content h4 {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
}

.notice-content p {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.inline-action-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  flex-shrink: 0;
}

.inline-action-btn.primary {
  background: #667eea;
  color: white;
}

.inline-action-btn.primary:hover {
  background: #5a6fd6;
}

.inline-action-btn.success {
  background: #22c55e;
  color: white;
}

.inline-action-btn.success:hover {
  background: #16a34a;
}

.notice {
  text-align: left;
  margin-bottom: 30px;
}

.notice h3 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notice-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  background: #fff3cd;
  border-radius: 8px;
  border: 1px solid #ffeaa7;
}

.notice-icon-span {
  margin-right: 10px;
  font-size: 16px;
}

.notice-item span:last-child {
  font-size: 14px;
  color: #856404;
  flex: 1;
}

.start-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.start-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(102, 126, 234, 0.4);
}

.start-btn:active:not(:disabled) {
  transform: translateY(0);
}

.start-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes fadeInUp {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 480px) {
  .intro-card {
    padding: 30px 20px;
  }

  .test-info {
    flex-direction: column;
    gap: 15px;
  }

  .notice-item {
    padding: 8px 10px;
  }
}
</style>

<style>
.test-loading {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.loading-content {
  text-align: center;
  color: white;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  border-top: 4px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>