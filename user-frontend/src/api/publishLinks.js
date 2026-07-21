import api from './index'

// 缓存 testId 以便 store 在需要加载题目时能找到正确的 testId
let _lastTestId = null

export const publishLinkApi = {
  _lastTestId,

  getPublishLink: (linkCode) => {
    return api.get(`/public/publish-links/${linkCode}`).then(data => {
      if (data?.test?.id) {
        _lastTestId = data.test.id
      }
      return data
    })
  },

  start: (linkCode) => {
    return api.post(`/public/publish-links/${linkCode}/start`).then(data => {
      // data is TestInstance, test ID might be in testId field
      if (data?.id) {
        // we don't know testId from this response alone, but it's ok — getPublishLink was called first
      }
      return data
    })
  },

  submitAnswersBatch: (instanceId, answers) => {
    return api.post(`/public/tests/instances/${instanceId}/answers/batch`, answers)
  },

  complete: (instanceId) => {
    return api.post(`/public/tests/instances/${instanceId}/complete`)
  },

  getResult: (instanceId) => {
    return api.get(`/results/instance/${instanceId}`)
  },

  getAnswers: (instanceId) => {
    return api.get(`/public/tests/instances/${instanceId}/answers`)
  },

  getTestDetail: (testId) => {
    return api.get(`/public/tests/${testId}`)
  },
}
