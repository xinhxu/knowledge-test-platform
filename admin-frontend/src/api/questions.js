import request from './index'

export const questionApi = {
  getQuestions: (params) => {
    return request.get('/questions', { params })
  },

  getQuestionById: (id) => {
    return request.get(`/questions/${id}`)
  },

  createQuestion: (data) => {
    return request.post('/questions', data)
  },

  updateQuestion: (id, data) => {
    return request.put(`/questions/${id}`, data)
  },

  deleteQuestion: (id) => {
    return request.delete(`/questions/${id}`)
  },

  batchDeleteQuestions: (ids) => {
    return request.delete('/questions/batch', { data: { ids } })
  },

  getQuestionStats: () => {
    return request.get('/questions/stats')
  },
}