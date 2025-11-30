import axios from 'axios'

const api = axios.create({
  baseURL: '/api/generator',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    return Promise.reject(error)
  }
)

/**
 * 获取支持的表列表
 */
export const getTables = () => {
  return api.get('/tables')
}

/**
 * 生成数据
 * @param {Object} request - 生成请求
 * @param {string} request.tableName - 表名
 * @param {number} request.count - 生成数量
 * @param {Object} request.fields - 字段配置（可选）
 */
export const generateData = (request) => {
  return api.post('/generate', request)
}

/**
 * 批量生成数据（快速生成）
 * @param {Object} params - 参数对象
 */
export const batchGenerate = (params) => {
  return api.post('/batch-generate', null, { params })
}

/**
 * 批量生成数据（高级模式）
 * @param {Object} request - 批量生成请求
 */
export const batchGenerateData = (request) => {
  return api.post('/batchGenerateData', request)
}

export default api

