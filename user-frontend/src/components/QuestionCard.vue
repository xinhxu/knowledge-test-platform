<template>
  <div class="question-card">
    <h2 class="question-text">{{ question.question }}</h2>

    <div class="options">
      <button
        v-for="(option, index) in question.options"
        :key="index"
        class="option-btn"
        :class="{
          selected: selectedAnswer === index,
          correct: showCorrect && index === question.correctAnswer,
          incorrect: showCorrect && selectedAnswer === index && index !== question.correctAnswer
        }"
        @click="selectAnswer(index)"
        :disabled="disabled"
      >
        <div class="option-content">
          <span class="option-letter">{{ String.fromCharCode(65 + index) }}</span>
          <span class="option-text">{{ option }}</span>
        </div>
        <div class="option-indicator" v-if="showCorrect">
          <span v-if="index === question.correctAnswer" class="correct-indicator">✓</span>
          <span v-else-if="selectedAnswer === index && index !== question.correctAnswer" class="incorrect-indicator">✗</span>
        </div>
      </button>
    </div>

    <div class="question-hint" v-if="question.hint && showHint">
      <div class="hint-icon">💡</div>
      <span class="hint-text">{{ question.hint }}</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'QuestionCard',
  props: {
    question: {
      type: Object,
      required: true
    },
    selectedAnswer: {
      type: Number,
      default: null
    },
    disabled: {
      type: Boolean,
      default: false
    },
    showCorrect: {
      type: Boolean,
      default: false
    },
    showHint: {
      type: Boolean,
      default: false
    }
  },
  emits: ['select-answer'],
  setup(props, { emit }) {
    const selectAnswer = (answerIndex) => {
      if (!props.disabled) {
        emit('select-answer', answerIndex)
      }
    }

    return {
      selectAnswer
    }
  }
}
</script>

<style scoped>
.question-card {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.question-text {
  font-size: 20px;
  font-weight: 500;
  color: #333;
  margin-bottom: 30px;
  line-height: 1.6;
  text-align: center;
}

.options {
  margin-bottom: 20px;
}

.option-btn {
  width: 100%;
  padding: 16px 20px;
  margin-bottom: 12px;
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: space-between;
  text-align: left;
  position: relative;
  overflow: hidden;
}

.option-btn:hover:not(:disabled) {
  border-color: #667eea;
  background: #f8f9ff;
  transform: translateY(-1px);
}

.option-btn.selected {
  border-color: #667eea;
  background: #667eea;
  color: white;
}

.option-btn.correct {
  border-color: #4CAF50;
  background: #4CAF50;
  color: white;
}

.option-btn.incorrect {
  border-color: #f44336;
  background: #f44336;
  color: white;
}

.option-btn:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.option-content {
  display: flex;
  align-items: center;
  flex: 1;
}

.option-letter {
  width: 32px;
  height: 32px;
  background: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 12px;
  font-size: 14px;
  transition: all 0.2s;
}

.option-btn.selected .option-letter,
.option-btn.correct .option-letter,
.option-btn.incorrect .option-letter {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.option-text {
  flex: 1;
  font-size: 16px;
  line-height: 1.4;
}

.option-indicator {
  font-size: 18px;
  font-weight: bold;
}

.correct-indicator {
  color: white;
  animation: bounceIn 0.3s ease;
}

.incorrect-indicator {
  color: white;
  animation: bounceIn 0.3s ease;
}

@keyframes bounceIn {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

.question-hint {
  display: flex;
  align-items: center;
  background: #fff3cd;
  border: 1px solid #ffeaa7;
  border-radius: 8px;
  padding: 12px 16px;
  margin-top: 16px;
}

.hint-icon {
  margin-right: 8px;
  font-size: 16px;
}

.hint-text {
  color: #856404;
  font-size: 14px;
  line-height: 1.4;
}

@media (max-width: 480px) {
  .question-card {
    padding: 20px;
  }

  .question-text {
    font-size: 18px;
  }

  .option-btn {
    padding: 14px 16px;
  }

  .option-letter {
    width: 28px;
    height: 28px;
    margin-right: 10px;
  }

  .option-text {
    font-size: 15px;
  }
}
</style>