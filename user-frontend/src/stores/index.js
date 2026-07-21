import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { publishLinkApi } from '../api/publishLinks'

export const useTestStore = defineStore('test', () => {
  const linkCode = ref('')
  const currentInstanceId = ref(null)
  const currentTest = ref(null)
  const currentQuestionIndex = ref(0)
  const answers = ref([])
  const isTestStarted = ref(false)
  const isTestCompleted = ref(false)
  const startTime = ref(null)
  const result = ref(null)

  const currentQuestion = computed(() => {
    if (!currentTest.value || currentQuestionIndex.value >= (currentTest.value.questions?.length || 0)) {
      return null
    }
    return currentTest.value.questions[currentQuestionIndex.value]
  })

  const progress = computed(() => {
    if (!currentTest.value?.questions?.length) return 0
    const answeredCount = answers.value.filter(a => a !== undefined && a !== null).length
    return Math.round((answeredCount / currentTest.value.questions.length) * 100)
  })

  function setPublishLink(nextLinkCode, test) {
    linkCode.value = nextLinkCode
    currentTest.value = test
  }

  function startInstance(instanceId, test) {
    currentInstanceId.value = instanceId
    currentTest.value = test
    currentQuestionIndex.value = 0
    answers.value = []
    isTestStarted.value = true
    isTestCompleted.value = false
    startTime.value = new Date()
    result.value = null
  }

  async function startInstanceAsync(instanceId) {
    const needsLoad = !currentTest.value || !currentTest.value.questions || !currentTest.value.questions.length
    if (needsLoad) {
      let testId = currentTest.value?.id
      // Spring Boot exposes the internal \"id\" field via Jackson — but the publish-link endpoint wraps it in a Map. The axios interceptor unwraps response.data, so the test object inside has \"id\".
      if (!testId && currentTest.value?.testId) {
        testId = currentTest.value.testId
      }
      if (!testId && publishLinkApi._lastTestId) {
        testId = publishLinkApi._lastTestId
      }
      if (!testId) {
        console.warn('startInstanceAsync: unable to determine testId; questions may already be loaded. currentTest keys:', Object.keys(currentTest.value || {}))
        // as a fallback, try to proceed with what we have; maybe questions were already loaded
        return startInstance(instanceId, currentTest.value)
      }
      const test = await publishLinkApi.getTestDetail(testId)
      currentTest.value = test
    }
    startInstance(instanceId, currentTest.value)
  }

  function answerQuestion(answerIndex) {
    answers.value[currentQuestionIndex.value] = answerIndex
  }

  function nextQuestion() {
    if (currentQuestionIndex.value < (currentTest.value?.questions?.length || 0) - 1) {
      currentQuestionIndex.value += 1
    }
  }

  function previousQuestion() {
    if (currentQuestionIndex.value > 0) {
      currentQuestionIndex.value -= 1
    }
  }

  function completeTest(testResult) {
    isTestCompleted.value = true
    result.value = testResult
  }

  function setCompletedInstance(instanceId, testResult) {
    currentInstanceId.value = instanceId
    isTestStarted.value = false
    isTestCompleted.value = true
    result.value = testResult
  }

  function hydrateResult(testResult) {
    result.value = testResult
  }

  function resetForRetest() {
    currentInstanceId.value = null
    currentQuestionIndex.value = 0
    answers.value = []
    isTestStarted.value = false
    isTestCompleted.value = false
    startTime.value = null
    result.value = null
  }

  function resetTest() {
    linkCode.value = ''
    currentInstanceId.value = null
    currentTest.value = null
    currentQuestionIndex.value = 0
    answers.value = []
    isTestStarted.value = false
    isTestCompleted.value = false
    startTime.value = null
    result.value = null
  }

  return {
    linkCode,
    currentInstanceId,
    currentTest,
    currentQuestionIndex,
    answers,
    isTestStarted,
    isTestCompleted,
    startTime,
    result,
    currentQuestion,
    progress,
    setPublishLink,
    startInstance,
    startInstanceAsync,
    answerQuestion,
    nextQuestion,
    previousQuestion,
    completeTest,
    setCompletedInstance,
    hydrateResult,
    resetForRetest,
    resetTest,
  }
})
