<template>
  <div class="test-question" v-if="currentQuestion">
    <div class="container">
      <ProgressBar :current="currentQuestionIndex + 1" :total="totalQuestions" />

      <transition name="slide-fade" mode="out-in">
        <QuestionCard
          :key="currentQuestionIndex"
          :question="normalizedQuestion"
          :selected-answer="selectedAnswer"
          :disabled="isSubmitting"
          @select-answer="selectAnswer"
        />
      </transition>

      <div class="navigation">
        <button
          class="nav-btn prev-btn"
          :disabled="currentQuestionIndex === 0 || isSubmitting"
          @click="goToPrevious"
        >
          <span class="nav-icon">←</span>
          <span class="nav-text">上一题</span>
        </button>
        <button
          class="nav-btn next-btn"
          :disabled="selectedAnswer === null || isSubmitting || !hasOptions"
          @click="goToNext"
          :class="{ loading: isSubmitting && isLastQuestion }"
        >
          <span v-if="isSubmitting && isLastQuestion" class="btn-spinner"></span>
          <span class="nav-text">{{ isLastQuestion ? '完成测试' : '下一题' }}</span>
          <span v-if="!isLastQuestion" class="nav-icon">→</span>
        </button>
      </div>
    </div>
  </div>

  <div class="test-loading" v-else>
    <div class="loading-content">
      <div class="spinner"></div>
      <p>正在加载题目...</p>
    </div>
  </div>
</template>

<script>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTestStore } from '../stores'
import ProgressBar from '../components/ProgressBar.vue'
import QuestionCard from '../components/QuestionCard.vue'
import { publishLinkApi } from '../api/publishLinks'

export default {
  name: 'TestQuestion',
  components: {
    ProgressBar,
    QuestionCard,
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const testStore = useTestStore()

    const selectedAnswer = ref(null)
    const isSubmitting = ref(false)

    const currentQuestionIndex = computed(() => testStore.currentQuestionIndex)
    const totalQuestions = computed(() => testStore.currentTest?.questions?.length || 0)
    const isLastQuestion = computed(() => currentQuestionIndex.value === totalQuestions.value - 1)
    const currentQuestion = computed(() => testStore.currentQuestion)
    const hasOptions = computed(() => (normalizedQuestion.value?.options?.length || 0) > 0)
    const normalizedQuestion = computed(() => {
      if (!currentQuestion.value) return null
      return {
        ...currentQuestion.value,
        question: currentQuestion.value.questionText || currentQuestion.value.question,
        options: (currentQuestion.value.options || []).map(option => option.optionText || option.text || option.optionValue || option),
      }
    })

    watch(currentQuestionIndex, () => {
      window.scrollTo({ top: 0, behavior: 'smooth' })
      selectedAnswer.value = testStore.answers[currentQuestionIndex.value] ?? null
    }, { immediate: true })

    if (!testStore.isTestStarted || !testStore.currentTest || String(testStore.currentInstanceId) !== route.params.instanceId) {
      router.push(`/link/${route.params.linkCode}`)
    }

    const selectAnswer = (answerIndex) => {
      selectedAnswer.value = answerIndex
      testStore.answerQuestion(answerIndex)
    }

    const goToPrevious = () => {
      if (currentQuestionIndex.value > 0) {
        testStore.previousQuestion()
      }
    }

    const goToNext = async () => {
      if (selectedAnswer.value === null || isSubmitting.value) return

      if (!hasOptions.value) {
        alert('当前题目缺少选项数据，请联系管理员补充题库')
        return
      }

      if (isLastQuestion.value) {
        await completeTest()
      } else {
        testStore.nextQuestion()
      }
    }

    const completeTest = async () => {
      isSubmitting.value = true

      try {
        const answers = testStore.answers.map((answer, index) => {
          const question = testStore.currentTest.questions[index]
          const option = question.options?.[answer]
          return {
            questionId: question.id,
            optionId: option?.id,
          }
        })

        await publishLinkApi.submitAnswersBatch(route.params.instanceId, answers)
        await publishLinkApi.complete(route.params.instanceId)
        testStore.completeTest({
          instanceId: route.params.instanceId,
          linkCode: route.params.linkCode,
        })
        router.push(`/link/${route.params.linkCode}/result/${route.params.instanceId}`)
      } catch (error) {
        console.error('提交测试失败:', error)
        alert('提交失败，请检查网络连接后重试')
      } finally {
        isSubmitting.value = false
      }
    }

    return {
      currentQuestion,
      normalizedQuestion,
      currentQuestionIndex,
      totalQuestions,
      isLastQuestion,
      isSubmitting,
      selectedAnswer,
      selectAnswer,
      goToPrevious,
      goToNext,
      hasOptions,
    }
  },
}
</script>

<style scoped>
.test-question {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
  animation: fadeIn 0.5s ease;
}

.container {
  max-width: 600px;
  margin: 0 auto;
}

.navigation {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-top: 30px;
}

.nav-btn {
  flex: 1;
  padding: 16px 24px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
}

.nav-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.nav-btn:hover:not(:disabled)::before {
  left: 100%;
}

.prev-btn {
  background: #f0f0f0;
  color: #666;
}

.prev-btn:hover:not(:disabled) {
  background: #e0e0e0;
  transform: translateX(-2px);
}

.next-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.next-btn:hover:not(:disabled) {
  transform: translateX(2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

.nav-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

.nav-icon {
  font-weight: bold;
  font-size: 18px;
}

.nav-text {
  font-weight: 500;
}

.btn-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
}

.test-loading {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-content {
  text-align: center;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e0e0e0;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes fadeIn {
  0% { opacity: 0; }
  100% { opacity: 1; }
}

.slide-fade-enter-active {
  transition: all 0.3s ease;
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from {
  transform: translateX(30px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateX(-30px);
  opacity: 0;
}

@media (max-width: 480px) {
  .test-question {
    padding: 10px;
  }
}
</style>
