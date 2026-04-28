import request from './index'

export const examApi = {
  getExams: (params) => {
    return request.get('/exams', { params })
  },

  getExamById: (id) => {
    return request.get(`/exams/${id}`)
  },

  createExam: (data) => {
    return request.post('/exams', data)
  },

  updateExam: (id, data) => {
    return request.put(`/exams/${id}`, data)
  },

  deleteExam: (id) => {
    return request.delete(`/exams/${id}`)
  },

  publishExam: (id) => {
    return request.post(`/exams/${id}/publish`)
  },

  unpublishExam: (id) => {
    return request.post(`/exams/${id}/unpublish`)
  },

  getExamStats: (id) => {
    return request.get(`/exams/${id}/stats`)
  },
}