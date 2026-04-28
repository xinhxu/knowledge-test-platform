import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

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
