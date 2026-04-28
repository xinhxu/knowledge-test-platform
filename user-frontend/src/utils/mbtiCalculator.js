import { MBTI_TYPES } from './mbtiData.js'

// MBTI测试题目和维度映射
export const MBTI_QUESTIONS = [
  // 外向(E) vs 内向(I) - 15题
  { question: "在社交场合中，你更倾向于：", options: ["主动与陌生人交谈", "等待别人来与你交谈"], dimension: "EI", score: [1, 0] },
  { question: "你从哪里获得能量？", options: ["与他人互动", "独处和反思"], dimension: "EI", score: [1, 0] },
  { question: "你喜欢的工作环境是：", options: ["开放、团队合作", "安静、独立工作"], dimension: "EI", score: [1, 0] },
  { question: "你更喜欢：", options: ["边说边想", "先思考再说"], dimension: "EI", score: [1, 0] },
  { question: "你更倾向于：", options: ["广交朋友", "少数知心朋友"], dimension: "EI", score: [1, 0] },
  { question: "在会议中，你通常：", options: ["积极发言", "倾听为主"], dimension: "EI", score: [1, 0] },
  { question: "你更喜欢：", options: ["参与式活动", "观察式活动"], dimension: "EI", score: [1, 0] },
  { question: "你的社交风格是：", options: ["外向、健谈", "内向、谨慎"], dimension: "EI", score: [1, 0] },
  { question: "你更喜欢的工作方式是：", options: ["团队协作", "独立工作"], dimension: "EI", score: [1, 0] },
  { question: "在休闲时间，你更愿意：", options: ["参加社交活动", "在家安静休息"], dimension: "EI", score: [1, 0] },
  { question: "你更倾向于：", options: ["表达自己的想法", "保留个人观点"], dimension: "EI", score: [1, 0] },
  { question: "面对新环境时，你：", options: ["主动融入", "谨慎观察"], dimension: "EI", score: [1, 0] },
  { question: "你更喜欢：", options: ["多任务处理", "专注于一件事"], dimension: "EI", score: [1, 0] },
  { question: "在决策时，你更依赖：", options: ["与他人讨论", "个人思考"], dimension: "EI", score: [1, 0] },
  { question: "你的生活节奏通常是：", options: ["快节奏、活跃", "慢节奏、沉稳"], dimension: "EI", score: [1, 0] },

  // 感觉(S) vs 直觉(N) - 15题
  { question: "你更关注：", options: ["具体的事实", "可能性和潜力"], dimension: "SN", score: [1, 0] },
  { question: "学习新技能时，你更喜欢：", options: ["逐步实践", "先了解整体概念"], dimension: "SN", score: [1, 0] },
  { question: "你更相信：", options: ["实际经验", "直觉和灵感"], dimension: "SN", score: [1, 0] },
  { question: "你更喜欢处理：", options: ["具体细节", "整体概念"], dimension: "SN", score: [1, 0] },
  { question: "在工作中，你更看重：", options: ["准确性和精确性", "创新和想象力"], dimension: "SN", score: [1, 0] },
  { question: "你更喜欢：", options: ["传统方法", "新颖方法"], dimension: "SN", score: [1, 0] },
  { question: "你更感兴趣的是：", options: ["实际结果", "潜在可能性"], dimension: "SN", score: [1, 0] },
  { question: "你更倾向于：", options: ["遵循规则", "寻找新的方式"], dimension: "SN", score: [1, 0] },
  { question: "你更喜欢：", options: ["具体明确的指导", "开放式的探索"], dimension: "SN", score: [1, 0] },
  { question: "你更关注：", options: ["现在和这里", "未来和远方"], dimension: "SN", score: [1, 0] },
  { question: "你更相信：", options: ["已验证的事实", "理论和假设"], dimension: "SN", score: [1, 0] },
  { question: "你更喜欢：", options: ["实用性的解决方案", "创新的解决方案"], dimension: "SN", score: [1, 0] },
  { question: "在处理信息时，你更关注：", options: ["具体细节", "整体模式"], dimension: "SN", score: [1, 0] },
  { question: "你更喜欢：", options: ["已知和熟悉的事物", "未知和新奇的事物"], dimension: "SN", score: [1, 0] },
  { question: "你更倾向于：", options: ["实际和现实", "理想和抽象"], dimension: "SN", score: [1, 0] },

  // 思维(T) vs 情感(F) - 15题
  { question: "做决定时，你更依赖：", options: ["逻辑分析", "个人价值观"], dimension: "TF", score: [1, 0] },
  { question: "你更看重：", options: ["客观公正", "人情味"], dimension: "TF", score: [1, 0] },
  { question: "在冲突中，你更倾向于：", options: ["坚持原则", "寻求和谐"], dimension: "TF", score: [1, 0] },
  { question: "你更相信：", options: ["理性分析", "直觉感受"], dimension: "TF", score: [1, 0] },
  { question: "你更喜欢：", options: ["直接的反馈", "温和的表达"], dimension: "TF", score: [1, 0] },
  { question: "在评价他人时，你更关注：", options: ["能力和成就", "动机和意图"], dimension: "TF", score: [1, 0] },
  { question: "你更倾向于：", options: ["公平和一致", "同情和理解"], dimension: "TF", score: [1, 0] },
  { question: "你更重视：", options: ["正确性", "和谐性"], dimension: "TF", score: [1, 0] },
  { question: "在做决定时，你更考虑：", options: ["客观事实", "对他人的影响"], dimension: "TF", score: [1, 0] },
  { question: "你更喜欢：", options: ["批评性的反馈", "鼓励性的反馈"], dimension: "TF", score: [1, 0] },
  { question: "你更倾向于：", options: ["逻辑推理", "情感共鸣"], dimension: "TF", score: [1, 0] },
  { question: "你更相信：", options: ["数据和证据", "人际关系"], dimension: "TF", score: [1, 0] },
  { question: "你更看重：", options: ["效率和结果", "过程和体验"], dimension: "TF", score: [1, 0] },
  { question: "你更倾向于：", options: ["坦率直接", "委婉含蓄"], dimension: "TF", score: [1, 0] },
  { question: "你更相信：", options: ["头脑", "心灵"], dimension: "TF", score: [1, 0] },

  // 判断(J) vs 知觉(P) - 15题
  { question: "你更喜欢：", options: ["计划先行", "随机应变"], dimension: "JP", score: [1, 0] },
  { question: "你的生活方式更倾向于：", options: ["有条理、有组织", "灵活、随意"], dimension: "JP", score: [1, 0] },
  { question: "你更喜欢：", options: ["尽早完成任务", "临近截止日期再完成"], dimension: "JP", score: [1, 0] },
  { question: "你更重视：", options: ["结构和秩序", "自由和选择"], dimension: "JP", score: [1, 0] },
  { question: "你更倾向于：", options: ["做出决定并坚持", "保持开放的选项"], dimension: "JP", score: [1, 0] },
  { question: "你更喜欢：", options: ["明确的指导方针", "灵活的工作方式"], dimension: "JP", score: [1, 0] },
  { question: "你更享受：", options: ["完成项目", "开始新项目"], dimension: "JP", score: [1, 0] },
  { question: "你更倾向于：", options: ["按计划行事", "根据情况调整"], dimension: "JP", score: [1, 0] },
  { question: "你更喜欢：", options: ["有明确的目标", "探索各种可能"], dimension: "JP", score: [1, 0] },
  { question: "你更看重：", options: ["准时和效率", "灵活和适应性"], dimension: "JP", score: [1, 0] },
  { question: "你更倾向于：", options: ["快速做决定", "收集更多信息"], dimension: "JP", score: [1, 0] },
  { question: "你更喜欢：", options: ["有序的环境", "多变的环境"], dimension: "JP", score: [1, 0] },
  { question: "你更享受：", options: ["完成和结束", "开始和新体验"], dimension: "JP", score: [1, 0] },
  { question: "你更倾向于：", options: ["控制和预测", "适应和变化"], dimension: "JP", score: [1, 0] },
  { question: "你更喜欢：", options: ["确定的答案", "开放的探索"], dimension: "JP", score: [1, 0] }
]

// 计算MBTI结果
export function calculateMBTI(answers) {
  if (!answers || answers.length < 60) {
    throw new Error('答案不完整，需要60个答案')
  }

  // 初始化各维度得分
  let eiScore = 0, snScore = 0, tfScore = 0, jpScore = 0
  let eiTotal = 0, snTotal = 0, tfTotal = 0, jpTotal = 0

  // 计算各维度得分
  answers.forEach((answer, index) => {
    const question = MBTI_QUESTIONS[index]
    if (!question || answer === undefined) return

    const score = question.score[answer] || 0

    switch (question.dimension) {
      case 'EI':
        eiScore += score
        eiTotal++
        break
      case 'SN':
        snScore += score
        snTotal++
        break
      case 'TF':
        tfScore += score
        tfTotal++
        break
      case 'JP':
        jpScore += score
        jpTotal++
        break
    }
  })

  // 计算百分比
  const eiPercentage = eiTotal > 0 ? Math.round((eiScore / eiTotal) * 100) : 50
  const snPercentage = snTotal > 0 ? Math.round((snScore / snTotal) * 100) : 50
  const tfPercentage = tfTotal > 0 ? Math.round((tfScore / tfTotal) * 100) : 50
  const jpPercentage = jpTotal > 0 ? Math.round((jpScore / jpTotal) * 100) : 50

  // 确定类型
  const eOrI = eiPercentage >= 50 ? 'E' : 'I'
  const sOrN = snPercentage >= 50 ? 'S' : 'N'
  const tOrF = tfPercentage >= 50 ? 'T' : 'F'
  const jOrP = jpPercentage >= 50 ? 'J' : 'P'

  const typeCode = eOrI + sOrN + tOrF + jOrP

  // 获取类型信息
  const typeInfo = MBTI_TYPES[typeCode] || {
    name: '未知类型',
    description: '您的性格类型信息暂无。',
    characteristics: [],
    strengths: [],
    weaknesses: [],
    suggestions: [],
    careers: [],
    dimensions: {}
  }

  // 构建维度数据
  const dimensions = {
    E_I: { name: '外向-内向', score: eiPercentage, labels: { left: '内向', right: '外向' } },
    S_N: { name: '感觉-直觉', score: snPercentage, labels: { left: '感觉', right: '直觉' } },
    T_F: { name: '思维-情感', score: tfPercentage, labels: { left: '思维', right: '情感' } },
    J_P: { name: '判断-知觉', score: jpPercentage, labels: { left: '判断', right: '知觉' } }
  }

  // 构建完整结果
  return {
    typeCode,
    typeName: typeInfo.name,
    description: typeInfo.description,
    characteristics: typeInfo.characteristics,
    strengths: typeInfo.strengths,
    weaknesses: typeInfo.weaknesses,
    suggestions: typeInfo.suggestions,
    careers: typeInfo.careers,
    dimensions,
    scores: {
      EI: eiPercentage,
      SN: snPercentage,
      TF: tfPercentage,
      JP: jpPercentage
    },
    completionTime: new Date().toISOString()
  }
}

// 生成默认的MBTI测试题目
export function getDefaultQuestions() {
  return MBTI_QUESTIONS.map((q, index) => ({
    id: index + 1,
    question: q.question,
    options: q.options
  }))
}

// 验证答案完整性
export function validateAnswers(answers) {
  if (!answers || !Array.isArray(answers)) {
    return { valid: false, message: '答案格式不正确' }
  }

  const answeredCount = answers.filter(a => a !== undefined && a !== null).length
  const totalQuestions = MBTI_QUESTIONS.length

  if (answeredCount < totalQuestions) {
    return {
      valid: false,
      message: `答案不完整，已完成 ${answeredCount}/${totalQuestions} 题`
    }
  }

  return { valid: true, message: '答案完整' }
}

// 计算答题进度
export function calculateProgress(answers) {
  if (!answers || !Array.isArray(answers)) return 0

  const answeredCount = answers.filter(a => a !== undefined && a !== null).length
  const totalQuestions = MBTI_QUESTIONS.length

  return Math.round((answeredCount / totalQuestions) * 100)
}