import { MBTI_TYPES } from './mbtiData'

function parseField(value) {
  if (value === null || value === undefined || value === '') return null
  if (typeof value === 'string') {
    const trimmed = value.trim()
    if (trimmed.startsWith('[')) {
      try { return JSON.parse(trimmed) } catch { return trimmed.split(',').map(s => s.trim()).filter(Boolean) }
    }
    if (trimmed.includes(',')) return trimmed.split(',').map(s => s.trim()).filter(Boolean)
    return [trimmed]
  }
  if (Array.isArray(value)) return value
  return null
}

function parseMbtiScores(raw) {
  if (!raw) return null
  if (typeof raw === 'object') return raw
  try { return JSON.parse(raw) } catch { return null }
}

function buildDimensions(mbtiType, mbtiScores) {
  const typeInfo = MBTI_TYPES[mbtiType]
  if (typeInfo?.dimensions) return typeInfo.dimensions

  const scores = parseMbtiScores(mbtiScores) || {}
  return {
    E_I: { name: '外向-内向', score: scores.E ?? scores.EI ?? 50, labels: { left: '内向', right: '外向' } },
    S_N: { name: '感觉-直觉', score: scores.S ?? scores.SN ?? 50, labels: { left: '感觉', right: '直觉' } },
    T_F: { name: '思维-情感', score: scores.T ?? scores.TF ?? 50, labels: { left: '思维', right: '情感' } },
    J_P: { name: '判断-知觉', score: scores.J ?? scores.JP ?? 50, labels: { left: '判断', right: '知觉' } },
  }
}

export function normalizeResult(result, test, answers) {
  if (!result) return null

  const typeCode = result.mbtiType || ''
  const typeInfo = MBTI_TYPES[typeCode] || {}

  const strengths = parseField(result.strengths)
  const weaknesses = parseField(result.weaknesses)
  const suggestions = parseField(result.recommendations)
  const careers = parseField(result.careerSuggestions)

  return {
    typeCode,
    typeName: typeInfo.name || typeCode,
    description: result.personalityDescription || typeInfo.description || '',
    characteristics: typeInfo.characteristics || [],
    strengths: strengths || typeInfo.strengths || [],
    weaknesses: weaknesses || typeInfo.weaknesses || [],
    suggestions: suggestions || typeInfo.suggestions || [],
    careers: careers || typeInfo.careers || [],
    dimensions: buildDimensions(typeCode, result.mbtiScores),
    scores: parseMbtiScores(result.mbtiScores) || {},
    completionTime: result.completedAt || result.completionTime,
    raw: result,
  }
}
