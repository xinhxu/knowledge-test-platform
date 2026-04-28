<template>
  <div class="test-result" v-if="displayResult">
    <div class="container">
      <ResultCard
        :result="displayResult"
        subtitle="您的MBTI性格类型分析结果"
      />

      <div class="actions">
        <button class="action-btn share-btn" @click="shareResult">
          <span class="btn-icon">📤</span>
          <span class="btn-text">分享结果</span>
        </button>
        <button class="action-btn download-btn" @click="downloadResult">
          <span class="btn-icon">📥</span>
          <span class="btn-text">保存结果</span>
        </button>
        <button class="action-btn retake-btn" @click="retakeTest" :disabled="retaking">
          <span class="btn-icon">🔄</span>
          <span class="btn-text">{{ getRetakeButtonText(retaking) }}</span>
        </button>
      </div>

      <div class="test-stats">
        <div class="stats-card">
          <h3>测试统计</h3>
          <div class="stats">
            <div class="stat-item">
              <span class="stat-value">{{ timeUsed }}</span>
              <span class="stat-label">答题时长</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ testDate }}</span>
              <span class="stat-label">完成时间</span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="hasDetailedAnswers(displayResult)" class="answer-analysis">
        <div class="analysis-card">
          <h3>答题归类</h3>
          <div class="analysis-groups">
            <div v-for="group in getAnswerGroups(displayResult)" :key="group.key" class="analysis-group">
              <div class="group-header">
                <div>
                  <div class="group-title">{{ group.title }}</div>
                  <div v-if="hasDimensionSummary(displayResult, group)" class="group-summary">{{ getAnswerGroupSummary(displayResult, group) }}</div>
                </div>
                <div class="group-count">{{ getAnswerGroupCountLabel(group) }}</div>
              </div>

              <div class="group-items">
                <div v-for="(item, index) in group.items" :key="`${group.key}-${item.questionId}`" class="group-item">
                  <div class="item-question">{{ getQuestionDisplay(item, index) }}</div>
                  <div class="item-answer">
                    <span class="item-answer-text">{{ getOptionDisplay(item) }}</span>
                    <span v-if="hasOptionTag(item)" class="item-tag">{{ getOptionTag(item) }}</span>
                  </div>
                  <div v-if="hasOptionPreference(item)" class="item-preference">{{ getOptionPreference(item) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div class="loading" v-else>
    <div class="spinner"></div>
    <p>正在生成测试结果...</p>
  </div>
</template>

<script>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTestStore } from '../stores'
import ResultCard from '../components/ResultCard.vue'
import dayjs from 'dayjs'
import { publishLinkApi } from '../api/publishLinks'
import { calculateMBTI } from '../utils/mbtiCalculator'
import { normalizeResult } from '../utils/resultNormalizer'

async function buildDisplayResult(instanceId, result, currentTest) {
  const testId = currentTest?.id || result?.testId
  const [answers, test] = await Promise.all([
    publishLinkApi.getAnswers(instanceId),
    testId ? publishLinkApi.getTestDetail(testId) : Promise.resolve(currentTest),
  ])
  return normalizeResult(result, test, answers)
}

function buildLocalAnswerGroups(test, answerIndexes) {
  if (!test?.questions?.length || !answerIndexes?.length) return []

  const groups = new Map()
  const dimensionNames = {
    'E/I': '外向 E / 内向 I',
    'S/N': '实感 S / 直觉 N',
    'T/F': '思考 T / 情感 F',
    'J/P': '判断 J / 感知 P',
  }

  test.questions.forEach((question, index) => {
    const selectedIndex = answerIndexes[index]
    if (selectedIndex === undefined || selectedIndex === null) return
    const option = question.options?.[selectedIndex]
    const key = question.dimension || 'OTHER'

    if (!groups.has(key)) {
      groups.set(key, {
        key,
        title: dimensionNames[key] || key,
        items: [],
      })
    }

    groups.get(key).items.push({
      questionId: question.id,
      question: question.questionText || question.question,
      option: option?.optionText || option?.text || option?.optionValue || '未匹配到选项',
      optionValue: option?.optionValue || '',
    })
  })

  return Array.from(groups.values())
}

function mergeLocalAnswerGroups(result, currentTest, answers) {
  return {
    ...result,
    answerGroups: result.answerGroups?.length ? result.answerGroups : buildLocalAnswerGroups(currentTest, answers),
  }
}

function getDimensionPreferenceLabel(item) {
  const value = item?.optionValue || ''
  if (value === 'E') return '偏向外向（E）'
  if (value === 'I') return '偏向内向（I）'
  if (value === 'S') return '偏向实感（S）'
  if (value === 'N') return '偏向直觉（N）'
  if (value === 'T') return '偏向思考（T）'
  if (value === 'F') return '偏向情感（F）'
  if (value === 'J') return '偏向判断（J）'
  if (value === 'P') return '偏向感知（P）'
  return ''
}

function buildFallbackResult(testStore) {
  if (!testStore.answers.length) return null
  return mergeLocalAnswerGroups(calculateMBTI(testStore.answers), testStore.currentTest, testStore.answers)
}

function formatScore(score) {
  return typeof score === 'number' ? score.toFixed(0) : score
}

function getRawDimensionScore(result, key) {
  const rawScores = result?.raw?.mbtiScores
  if (!rawScores) return null
  try {
    const parsed = typeof rawScores === 'string' ? JSON.parse(rawScores) : rawScores
    return parsed?.[key] ?? null
  } catch {
    return null
  }
}

function getDimensionSummary(result, dimensionKey, positiveKey, negativeKey) {
  const positive = getRawDimensionScore(result, positiveKey)
  const negative = getRawDimensionScore(result, negativeKey)
  if (positive === null || negative === null) return ''
  return `${dimensionKey}：${positiveKey} ${formatScore(positive)} / ${negativeKey} ${formatScore(negative)}`
}

function getAnswerGroupSummary(result, group) {
  if (group.key === 'E/I') return getDimensionSummary(result, '能量来源', 'E', 'I')
  if (group.key === 'S/N') return getDimensionSummary(result, '信息获取', 'S', 'N')
  if (group.key === 'T/F') return getDimensionSummary(result, '决策方式', 'T', 'F')
  if (group.key === 'J/P') return getDimensionSummary(result, '生活方式', 'J', 'P')
  return ''
}

function getAnswerGroupCountLabel(group) {
  return `${group.items.length} 题`
}

function getQuestionDisplay(item, index) {
  return `${index + 1}. ${item.question}`
}

function getOptionDisplay(item) {
  return item.option
}

function getOptionTag(item) {
  return item.optionValue || ''
}

function hasDetailedAnswers(result) {
  return Array.isArray(result?.answerGroups) && result.answerGroups.length > 0
}

function hasDimensionSummary(result, group) {
  return Boolean(getAnswerGroupSummary(result, group))
}

function hasOptionTag(item) {
  return Boolean(getOptionTag(item))
}

function hasOptionPreference(item) {
  return Boolean(getDimensionPreferenceLabel(item))
}

function getOptionPreference(item) {
  return getDimensionPreferenceLabel(item)
}

function getDimensionScorePercent(result, key) {
  return result?.dimensions?.[key]?.score ?? null
}

function hasDimensionPercent(result, key) {
  return getDimensionScorePercent(result, key) !== null
}

function getDimensionPercentLabel(result, key) {
  const value = getDimensionScorePercent(result, key)
  return value === null ? '' : `${value}%`
}

function getTypeCode(result) {
  return result?.typeCode || ''
}

function getTypeName(result) {
  return result?.typeName || ''
}

function getDescription(result) {
  return result?.description || ''
}

function getCharacteristics(result) {
  return result?.characteristics || []
}

function getStrengths(result) {
  return result?.strengths || []
}

function getWeaknesses(result) {
  return result?.weaknesses || []
}

function getSuggestions(result) {
  return result?.suggestions || []
}

function getCareers(result) {
  return result?.careers || []
}

function getAnswerGroups(result) {
  return result?.answerGroups || []
}

function getDisplayResult(result, testStore) {
  if (result?.typeCode) {
    return mergeLocalAnswerGroups(result, testStore.currentTest, testStore.answers)
  }
  return buildFallbackResult(testStore)
}

function getShareTypeText(result) {
  return `${getTypeCode(result)}（${getTypeName(result)}）`
}

function getDownloadCharacteristics(result) {
  return getCharacteristics(result).map(c => `• ${c}`).join('\n')
}

function getDownloadSuggestions(result) {
  return getSuggestions(result).map(s => `→ ${s}`).join('\n')
}

function getDownloadCareers(result) {
  return getCareers(result).join('、')
}

function getDownloadAnswerGroups(result) {
  return getAnswerGroups(result).map(group => {
    const items = group.items.map((item, index) => {
      const preference = getOptionPreference(item)
      return `  ${getQuestionDisplay(item, index)}\n     选择：${getOptionDisplay(item)}${preference ? `（${preference}）` : ''}`
    }).join('\n')
    return `${group.title}${getAnswerGroupSummary(result, group) ? `（${getAnswerGroupSummary(result, group)}）` : ''}\n${items}`
  }).join('\n\n')
}

function hasDownloadAnswerGroups(result) {
  return getAnswerGroups(result).length > 0
}

function getDownloadAnswerGroupsBlock(result) {
  if (!hasDownloadAnswerGroups(result)) return ''
  return `\n\n答题归类：\n${getDownloadAnswerGroups(result)}`
}

function getResultTitle(result) {
  return `${getTypeCode(result)}（${getTypeName(result)}）`
}

function getResultShareText(result) {
  return `我刚完成了MBTI性格测试，结果是${getResultTitle(result)}！快来测测你的性格类型吧！`
}

function canRetake() {
  return true
}

function getRetakeButtonText(retaking) {
  return retaking ? '重新开始中...' : '重新测试'
}

function getResultDownloadContent(result, testDate, linkCode) {
  return `
MBTI性格测试结果

测试时间：${testDate}
性格类型：${getResultTitle(result)}

性格描述：
${getDescription(result)}

性格特征：
${getDownloadCharacteristics(result) || ''}

${getSuggestions(result).length ? `发展建议：\n${getDownloadSuggestions(result)}` : ''}

${getCareers(result).length ? `适合职业：\n${getDownloadCareers(result)}` : ''}${getDownloadAnswerGroupsBlock(result)}

测试地址：${window.location.origin}/link/${linkCode}
      `.trim()
}

export default {
  name: 'TestResult',
  components: {
    ResultCard,
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const testStore = useTestStore()
    const retaking = ref(false)
    const loadingResult = ref(false)

    const result = computed(() => testStore.result)
    const displayResult = computed(() => getDisplayResult(result.value, testStore))
    const timeUsed = computed(() => {
      if (!testStore.startTime) return '未知'
      const end = result.value?.completionTime ? new Date(result.value.completionTime) : new Date()
      const duration = Math.round((end - testStore.startTime) / 1000)
      const minutes = Math.floor(duration / 60)
      const seconds = duration % 60
      return minutes > 0 ? `${minutes}分${seconds}秒` : `${seconds}秒`
    })

    const testDate = computed(() => {
      return result.value?.completionTime
        ? dayjs(result.value.completionTime).format('YYYY-MM-DD HH:mm')
        : dayjs().format('YYYY-MM-DD HH:mm')
    })

    onMounted(async () => {
      if (testStore.result?.typeCode) return
      loadingResult.value = true
      try {
        const serverResult = await publishLinkApi.getResult(route.params.instanceId)
        const nextDisplayResult = await buildDisplayResult(route.params.instanceId, serverResult, testStore.currentTest)
        testStore.setCompletedInstance(route.params.instanceId, nextDisplayResult)
      } catch {
        if (!testStore.answers.length) {
          router.replace(`/link/${route.params.linkCode}`)
        }
      } finally {
        loadingResult.value = false
      }
    })

    const shareResult = () => {
      const resultData = displayResult.value
      if (!resultData) return
      const shareText = getResultShareText(resultData)
      const shareUrl = `${window.location.origin}/link/${route.params.linkCode}`

      if (navigator.share) {
        navigator.share({
          title: 'MBTI性格测试结果',
          text: shareText,
          url: shareUrl,
        })
      } else {
        navigator.clipboard.writeText(`${shareText} ${shareUrl}`)
      }
    }

    const downloadResult = () => {
      const resultData = displayResult.value
      if (!resultData) return
      const content = getResultDownloadContent(resultData, testDate.value, route.params.linkCode)

      const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `MBTI测试结果_${resultData.typeCode}_${Date.now()}.txt`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)
    }

    const retakeTest = async () => {
      retaking.value = true
      try {
        const instance = await publishLinkApi.start(route.params.linkCode)
        const testId = testStore.currentTest?.id || result.value?.raw?.testId
        const test = testId ? await publishLinkApi.getTestDetail(testId) : null
        testStore.resetForRetest()
        if (!test) {
          router.replace(`/link/${route.params.linkCode}`)
          return
        }
        testStore.startInstance(instance.id, test)
        router.push(`/link/${route.params.linkCode}/test/${instance.id}`)
      } finally {
        retaking.value = false
      }
    }

    return {
      result,
      displayResult,
      timeUsed,
      testDate,
      retaking,
      loadingResult,
      shareResult,
      downloadResult,
      retakeTest,
      hasDetailedAnswers,
      getAnswerGroups,
      hasDimensionSummary,
      getAnswerGroupSummary,
      getAnswerGroupCountLabel,
      getQuestionDisplay,
      getOptionDisplay,
      hasOptionTag,
      getOptionTag,
      hasOptionPreference,
      getOptionPreference,
      getRetakeButtonText,
    }
  },
}
</script>

<style scoped>
.test-result {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  animation: fadeIn 0.5s ease;
}

.container {
  max-width: 600px;
  margin: 0 auto;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
  margin-bottom: 20px;
}

.action-btn {
  flex: 1;
  padding: 16px;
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

.action-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.action-btn:hover::before {
  left: 100%;
}

.action-btn:hover {
  transform: translateY(-2px);
}

.share-btn {
  background: #4CAF50;
  color: white;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.download-btn {
  background: #2196F3;
  color: white;
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
}

.retake-btn {
  background: white;
  color: #667eea;
  border: 2px solid #667eea;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.retake-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-icon {
  font-size: 18px;
}

.test-stats {
  margin-top: 20px;
}

.stats-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.stats-card h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  text-align: center;
}

.stats {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.answer-analysis {
  margin-top: 20px;
}

.analysis-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.analysis-card h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  text-align: center;
}

.analysis-groups {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.analysis-group {
  border: 1px solid #e8ecff;
  border-radius: 12px;
  overflow: hidden;
  background: #f8faff;
}

.group-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08), rgba(118, 75, 162, 0.08));
  border-bottom: 1px solid #e8ecff;
}

.group-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.group-summary {
  margin-top: 6px;
  font-size: 13px;
  color: #667eea;
}

.group-count {
  white-space: nowrap;
  font-size: 13px;
  color: #667eea;
  background: rgba(102, 126, 234, 0.12);
  border-radius: 999px;
  padding: 4px 10px;
}

.group-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
}

.group-item {
  padding-bottom: 12px;
  border-bottom: 1px dashed #dde3ff;
}

.group-item:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

.item-question {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 8px;
}

.item-answer {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.item-answer-text {
  font-size: 14px;
  color: #555;
  line-height: 1.6;
}

.item-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 24px;
  padding: 0 8px;
  border-radius: 999px;
  background: #667eea;
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.item-preference {
  margin-top: 6px;
  font-size: 13px;
  color: #764ba2;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: #f5f5f5;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e0e0e0;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes fadeIn {
  0% { opacity: 0; }
  100% { opacity: 1; }
}
</style>
