import request from './index'

export const categoryApi = {
  getCategories: (params) => {
    return request.get('/categories', { params })
  },

  getCategoryById: (id) => {
    return request.get(`/categories/${id}`)
  },

  createCategory: (data) => {
    return request.post('/categories', data)
  },

  updateCategory: (id, data) => {
    return request.put(`/categories/${id}`, data)
  },

  deleteCategory: (id) => {
    return request.delete(`/categories/${id}`)
  },

  getCategoryTree: () => {
    return request.get('/categories/tree')
  },
}