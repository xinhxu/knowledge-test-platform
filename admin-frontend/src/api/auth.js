import request from './index'

export const authApi = {
  login: (data) => {
    return request.post('/auth/login', data)
  },

  logout: () => {
    return request.post('/auth/logout')
  },

  getProfile: () => {
    return request.get('/auth/profile')
  },

  refreshToken: () => {
    return request.post('/auth/refresh')
  },
}