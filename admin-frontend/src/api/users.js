import request from './index'

export const userApi = {
  getUsers: (params) => {
    return request.get('/users', { params })
  },

  getUserById: (id) => {
    return request.get(`/users/${id}`)
  },

  createUser: (data) => {
    return request.post('/users', data)
  },

  updateUser: (id, data) => {
    return request.put(`/users/${id}`, data)
  },

  deleteUser: (id) => {
    return request.delete(`/users/${id}`)
  },

  batchDeleteUsers: (ids) => {
    return request.delete('/users/batch', { data: { ids } })
  },
}