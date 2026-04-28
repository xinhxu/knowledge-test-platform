<template>
  <div class="test-intro">
    <div class="container">
      <div class="intro-card">
        <div class="header-section">
          <div class="test-icon">🧠</div>
          <h1 class="title">{{ testData?.title || 'MBTI性格测试' }}</h1>
          <p class="description">{{ testData?.description || '通过科学的问题了解您的性格类型，帮助您更好地认识自己。' }}</p>
        </div>

        <div class="test-info">
          <div class="info-card">
            <div class="info-icon">📝</div>
            <div class="info-content">
              <span class="label">题目数量</span>
              <span class="value">{{ testData?.questionCount || 60 }}题</span>
            </div>
          </div>
          <div class="info-card">
            <div class="info-icon">⏱️</div>
            <div class="info-content">
              <span class="label">预计时间</span>
              <span class="value">{{ testData?.estimatedTime || 10 }}分钟</span>
            </div>
          </div>
        </div>

        <div class="features-section">
          <h3>测试特色</h3>
          <div class="features">
            <div class="feature-item">
              <div class="feature-icon">🎯</div>
              <div class="feature-content">
                <h4>精准分析</h4>
                <p>基于MBTI理论的16型人格分析</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">📊</div>
              <div class="feature-content">
                <h4>详细报告</h4>
                <p>包含维度得分、性格特征和发展建议</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">💡</div>
              <div class="feature-content">
                <h4>实用建议</h4>
                <p>提供职业推荐和个人成长指导</p>
              </div>
            </div>
          </div>
        </div>

        <div class="notice">
          <h3>注意事项</h3>
          <div class="notice-list">
            <div class="notice-item">
              <span class="notice-icon">⚡</span>
              <span>请根据第一反应作答，无需过多思考</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon">✅</span>
              <span>所有题目都必须作答</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon">🎭</span>
              <span>答案无对错之分，请选择最符合您的选项</span>
            </div>
            <div class="notice-item">
              <span class="notice-icon">🔄</span>
              <span>测试过程中请勿刷新页面</span>
            </div>
          </div>
        </div>

        <button class="start-btn" @click="startTest" :disabled="isLoading">
          <span v-if="isLoading" class="btn-spinner"></span>
          {{ isLoading ? '准备中...' : '开始测试' }}
        </button>
      </div>
    </div>
  </div>
</template>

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

.features-section {
  margin-bottom: 30px;
}

.features-section h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  text-align: left;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feature-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 12px;
  text-align: left;
}

.feature-icon {
  font-size: 20px;
  margin-right: 12px;
}

.feature-content h4 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.feature-content p {
  font-size: 12px;
  color: #666;
  margin: 0;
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

.notice-icon {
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

  .features {
    gap: 8px;
  }

  .feature-item {
    padding: 10px;
  }

  .notice-item {
    padding: 8px 10px;
  }
}
</style>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'TestIntro',
  setup() {
    const router = useRouter()
    const isLoading = ref(false)
    const testData = ref({
      title: 'MBTI性格测试',
      description: '通过科学的问题了解您的性格类型，帮助您更好地认识自己。',
      questionCount: 60,
      estimatedTime: 10,
    })

    const startTest = async () => {
      isLoading.value = true
      try {
        router.push('/link/demo')
      } finally {
        isLoading.value = false
      }
    }

    return {
      testData,
      isLoading,
      startTest,
    }
  },
}
</script>

