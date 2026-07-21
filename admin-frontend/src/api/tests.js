import request from './index'

const TEST_BASE = '/api/v1/admin/tests'

export const testApi = {
  // 获取测试列表
  getTests: (params) => {
    return request.get(TEST_BASE, { params })
  },

  // 根据ID获取测试详情
  getTestById: (id) => {
    return request.get(`${TEST_BASE}/${id}`)
  },

  // 创建测试
  createTest: (data) => {
    return request.post(TEST_BASE, data)
  },

  // 更新测试
  updateTest: (id, data) => {
    return request.put(`${TEST_BASE}/${id}`, data)
  },

  // 删除测试
  deleteTest: (id) => {
    return request.delete(`${TEST_BASE}/${id}`)
  },

  // 发布测试
  publishTest: (id) => {
    return request.post(`${TEST_BASE}/${id}/publish`)
  },

  // 归档测试
  unpublishTest: (id) => {
    return request.post(`${TEST_BASE}/${id}/archive`)
  },

  // 复制测试
  copyTest: (id) => {
    return request.post(`${TEST_BASE}/${id}/copy`)
  },

  // 获取测试统计数据
  getTestStats: (id) => {
    return request.get(`${TEST_BASE}/${id}/stats`)
  },

  // 获取测试实例列表
  getTestInstances: (testId, params) => {
    return request.get(`${TEST_BASE}/${testId}/instances`, { params })
  },

  // 创建测试实例
  createTestInstance: (testId, data) => {
    return request.post(`${TEST_BASE}/${testId}/instances`, data)
  },

  // 删除测试实例
  deleteTestInstance: (testId, instanceId) => {
    return request.delete(`${TEST_BASE}/${testId}/instances/${instanceId}`)
  },

  // 批量生成测试实例
  batchCreateInstances: (testId, data) => {
    return request.post(`${TEST_BASE}/${testId}/instances/batch`, data)
  },

  // 获取测试结果列表
  getTestResults: (testId, params) => {
    return request.get(`${TEST_BASE}/${testId}/results`, { params })
  },

  // 导出测试结果
  exportTestResults: (testId, params) => {
    return request.get(`${TEST_BASE}/${testId}/results/export`, {
      params,
      responseType: 'blob'
    })
  },

  // 获取测试分类列表
  getTestCategories: () => {
    // TODO: 后端分类接口待实现，暂时返回硬编码数据
    return Promise.resolve({
      data: [
        { id: 1, name: '性格测试' },
        { id: 2, name: '职业测评' },
        { id: 3, name: '知识测验' },
        { id: 4, name: '能力评估' },
        { id: 5, name: '心理健康' }
      ]
    })
  },

  // 获取测试模板列表
  getTestTemplates: () => {
    return Promise.resolve([])
  },

  // 创建发布链接
  createPublishLink: (testId) => {
    return request.post(`${TEST_BASE}/${testId}/publish-links`)
  },

  // 获取发布链接列表
  getPublishLinks: (testId) => {
    return request.get(`${TEST_BASE}/${testId}/publish-links`)
  },

  // 获取发布链接详情
  getPublishLinkDetail: (linkId) => {
    return request.get(`/v1/admin/publish-links/${linkId}`)
  },

  // 关闭发布链接
  closePublishLink: (linkId) => {
    return request.post(`/v1/admin/publish-links/${linkId}/close`)
  },
}