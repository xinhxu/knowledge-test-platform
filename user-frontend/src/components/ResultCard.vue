<template>
  <div class="result-card">
    <div class="result-header">
      <div class="success-icon">✓</div>
      <h1 class="result-title">测试完成</h1>
      <p class="result-subtitle">{{ subtitle }}</p>
    </div>

    <div class="personality-type">
      <div class="type-code">{{ result.typeCode }}</div>
      <div class="type-name">{{ result.typeName }}</div>
    </div>

    <div class="result-content">
      <!-- 维度得分展示 -->
      <div class="dimensions-section" v-if="result.dimensions">
        <h3>维度倾向</h3>
        <div class="dimensions">
          <div
            v-for="(dimension, key) in result.dimensions"
            :key="key"
            class="dimension-item"
          >
            <div class="dimension-info">
              <span class="dimension-name">{{ dimension.name }}</span>
              <span class="dimension-score">{{ getDominantLabel(dimension) }} · {{ getDominantPercent(dimension) }}</span>
            </div>
            <div class="dimension-percentages">
              <span class="dimension-percentage left">{{ dimension.labels.left }} {{ getLeftPercent(dimension) }}%</span>
              <span class="dimension-percentage right">{{ dimension.labels.right }} {{ getRightPercent(dimension) }}%</span>
            </div>
            <div class="dimension-bar">
              <div class="dimension-center-line"></div>
              <div class="dimension-range" :class="getRangeClass(dimension)" :style="getRangeStyle(dimension)"></div>
              <div class="dimension-indicator" :style="getIndicatorStyle(dimension)"></div>
            </div>
            <div class="dimension-labels">
              <span class="dimension-label-left">{{ dimension.labels.left }}</span>
              <span class="dimension-label-center">均衡</span>
              <span class="dimension-label-right">{{ dimension.labels.right }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 性格描述 -->
      <div class="description-section">
        <h3>性格描述</h3>
        <p class="description">{{ result.description }}</p>
      </div>

      <!-- 性格特征 -->
      <div class="characteristics-section">
        <h3>性格特征</h3>
        <div class="characteristics">
          <div
            v-for="(characteristic, index) in result.characteristics"
            :key="index"
            class="characteristic-item"
          >
            <span class="characteristic-icon">•</span>
            <span class="characteristic-text">{{ characteristic }}</span>
          </div>
        </div>
      </div>

      <!-- 优势与劣势 -->
      <div class="strengths-weaknesses-section" v-if="result.strengths || result.weaknesses">
        <div class="strengths" v-if="result.strengths">
          <h3>性格优势</h3>
          <div class="traits">
            <div
              v-for="(strength, index) in result.strengths"
              :key="index"
              class="trait-item strength"
            >
              <span class="trait-icon">✓</span>
              <span class="trait-text">{{ strength }}</span>
            </div>
          </div>
        </div>

        <div class="weaknesses" v-if="result.weaknesses">
          <h3>需要注意</h3>
          <div class="traits">
            <div
              v-for="(weakness, index) in result.weaknesses"
              :key="index"
              class="trait-item weakness"
            >
              <span class="trait-icon">!</span>
              <span class="trait-text">{{ weakness }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 发展建议 -->
      <div class="suggestions-section" v-if="result.suggestions">
        <h3>发展建议</h3>
        <div class="suggestions">
          <div
            v-for="(suggestion, index) in result.suggestions"
            :key="index"
            class="suggestion-item"
          >
            <span class="suggestion-icon">→</span>
            <span class="suggestion-text">{{ suggestion }}</span>
          </div>
        </div>
      </div>

      <!-- 职业推荐 -->
      <div class="careers-section" v-if="result.careers">
        <h3>适合职业</h3>
        <div class="careers">
          <div
            v-for="(career, index) in result.careers"
            :key="index"
            class="career-item"
          >
            {{ career }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
function clampPercent(value) {
  return Math.max(0, Math.min(100, Number(value) || 0))
}

function getRightPercentValue(dimension) {
  return clampPercent(dimension?.score)
}

function getLeftPercentValue(dimension) {
  return 100 - getRightPercentValue(dimension)
}

export default {
  name: 'ResultCard',
  props: {
    result: {
      type: Object,
      required: true
    },
    subtitle: {
      type: String,
      default: '您的性格类型分析结果'
    }
  },
  methods: {
    getLeftPercent(dimension) {
      return getLeftPercentValue(dimension)
    },
    getRightPercent(dimension) {
      return getRightPercentValue(dimension)
    },
    getDominantLabel(dimension) {
      const left = getLeftPercentValue(dimension)
      const right = getRightPercentValue(dimension)
      if (left === right) return '倾向均衡'
      return left > right ? `更偏向${dimension?.labels?.left}` : `更偏向${dimension?.labels?.right}`
    },
    getDominantPercent(dimension) {
      return `${Math.max(getLeftPercentValue(dimension), getRightPercentValue(dimension))}%`
    },
    getIndicatorStyle(dimension) {
      return {
        left: `${getRightPercentValue(dimension)}%`
      }
    },
    getRangeStyle(dimension) {
      const right = getRightPercentValue(dimension)
      if (right >= 50) {
        return {
          left: '50%',
          width: `${right - 50}%`
        }
      }
      return {
        left: `${right}%`,
        width: `${50 - right}%`
      }
    },
    getRangeClass(dimension) {
      return getRightPercentValue(dimension) >= 50 ? 'right-lean' : 'left-lean'
    }
  }
}
</script>

<style scoped>
.result-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  max-width: 600px;
  margin: 0 auto;
}

.result-header {
  text-align: center;
  margin-bottom: 30px;
}

.success-icon {
  width: 80px;
  height: 80px;
  background: #4CAF50;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  color: white;
  margin: 0 auto 20px;
  animation: bounceIn 0.6s ease;
}

.result-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.result-subtitle {
  font-size: 16px;
  color: #666;
}

.personality-type {
  text-align: center;
  margin-bottom: 30px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: white;
  animation: fadeInUp 0.6s ease 0.2s both;
}

.type-code {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
  letter-spacing: 4px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.type-name {
  font-size: 18px;
  opacity: 0.9;
}

.result-content {
  margin-bottom: 0;
}

.dimensions-section,
.description-section,
.characteristics-section,
.strengths-weaknesses-section,
.suggestions-section,
.careers-section {
  margin-bottom: 25px;
}

h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

h3::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e0e0e0;
  margin-left: 12px;
}

.description {
  font-size: 16px;
  color: #666;
  line-height: 1.6;
  text-align: justify;
}

/* 维度得分样式 */
.dimensions {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dimension-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
}

.dimension-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.dimension-name {
  font-weight: 600;
  color: #333;
}

.dimension-score {
  font-weight: bold;
  color: #667eea;
  font-size: 14px;
  text-align: right;
}

.dimension-percentages {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
  font-size: 13px;
}

.dimension-percentage {
  color: #666;
}

.dimension-percentage.left {
  text-align: left;
}

.dimension-percentage.right {
  text-align: right;
}

.dimension-bar {
  position: relative;
  width: 100%;
  height: 12px;
  background: linear-gradient(90deg, #8ec5fc 0%, #e7ecff 50%, #f6b2d3 100%);
  border-radius: 999px;
  overflow: hidden;
  margin-bottom: 8px;
}

.dimension-center-line {
  position: absolute;
  top: 0;
  left: 50%;
  width: 2px;
  height: 100%;
  background: rgba(102, 126, 234, 0.35);
  transform: translateX(-50%);
}

.dimension-range {
  position: absolute;
  top: 0;
  height: 100%;
  transition: all 0.8s ease;
  animation: slideInLeft 1s ease;
}

.dimension-range.left-lean {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.18), rgba(102, 126, 234, 0.55));
}

.dimension-range.right-lean {
  background: linear-gradient(90deg, rgba(118, 75, 162, 0.55), rgba(118, 75, 162, 0.18));
}

.dimension-indicator {
  position: absolute;
  top: 50%;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: white;
  border: 3px solid #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.28);
  transform: translate(-50%, -50%);
  transition: left 0.8s ease;
}

.dimension-labels {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.dimension-label-left {
  text-align: left;
}

.dimension-label-center {
  text-align: center;
  color: #667eea;
}

.dimension-label-right {
  text-align: right;
}

@media (max-width: 480px) {
  .dimension-info,
  .dimension-percentages {
    flex-direction: column;
    align-items: flex-start;
  }

  .dimension-score,
  .dimension-percentage.right {
    text-align: left;
  }
}

@media (prefers-reduced-motion: reduce) {
  .dimension-range,
  .dimension-indicator {
    transition: none;
    animation: none;
  }
}

@supports not (display: grid) {
  .dimension-labels {
    display: flex;
    justify-content: space-between;
  }

  .dimension-label-center {
    display: none;
  }
}

@media (max-width: 480px) {
  .dimension-labels {
    grid-template-columns: 1fr 1fr;
    row-gap: 4px;
  }

  .dimension-label-center {
    grid-column: 1 / -1;
    order: 3;
  }
}

@keyframes slideInLeft {
  0% {
    width: 0;
  }
}

@keyframes fadeInUp {
  0% {
    transform: translateY(20px);
    opacity: 0;
  }
  100% {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes bounceIn {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 特征列表样式 */
.characteristics,
.traits,
.suggestions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.characteristic-item,
.trait-item,
.suggestion-item {
  display: flex;
  align-items: flex-start;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
}

.characteristic-icon {
  color: #667eea;
  margin-right: 10px;
  font-weight: bold;
}

.characteristic-text,
.trait-text,
.suggestion-text {
  color: #666;
  flex: 1;
}

.trait-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  font-size: 10px;
  font-weight: bold;
}

.trait-item.strength .trait-icon {
  background: #4CAF50;
  color: white;
}

.trait-item.weakness .trait-icon {
  background: #ff9800;
  color: white;
}

.suggestion-icon {
  color: #667eea;
  margin-right: 10px;
  font-weight: bold;
}

/* 职业推荐样式 */
.careers {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 8px;
}

.career-item {
  padding: 8px 12px;
  background: #e8eaf6;
  border-radius: 6px;
  font-size: 14px;
  color: #3f51b5;
  text-align: center;
  transition: all 0.2s;
}

.career-item:hover {
  background: #667eea;
  color: white;
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .result-card {
    padding: 30px 20px;
  }

  .type-code {
    font-size: 36px;
  }

  .type-name {
    font-size: 16px;
  }

  .dimensions,
  .characteristics,
  .traits,
  .suggestions,
  .careers {
    grid-template-columns: 1fr;
  }

  .career-item {
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .careers {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>