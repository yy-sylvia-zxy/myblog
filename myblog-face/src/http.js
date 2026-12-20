import axios from 'axios'

// 后端地址只在这一个文件里维护；EventSource 也会复用 API_BASE。
export const API_BASE = 'http://localhost:8080'

// W10：所有普通 HTTP 请求共用这个 Axios 实例。
export const http = axios.create({
  baseURL: API_BASE,
  timeout: 8000
})

// 统一拆开后端 Result：成功返回 data，业务 code 非 0 时抛错给页面 catch。
export async function getData(url, config) {
  const { data: body } = await http.get(url, config)

  if (body.code !== 0) {
    throw new Error(body.message || 'request failed')
  }

  return body.data
}

// W11：POST/PUT 共用的写请求引擎，同样先检查 Result.code。
async function send(method, url, payload) {
  const { data: body } = await http[method](url, payload)

  if (body.code !== 0) {
    throw new Error(body.message || 'request failed')
  }

  return body.data
}

export const postData = (url, payload) => send('post', url, payload)
export const putData = (url, payload) => send('put', url, payload)
export const deleteData = url => send('delete', url, null)

// 轻量响应日志：挂在实际使用的 http 实例上。
http.interceptors.response.use(
  response => {
    console.log('[axios response]', response.config.url, response.status)
    return response
  },
  error => {
    const backendMessage = error.response?.data?.message
    if (backendMessage) {
      error.message = backendMessage
    }
    console.error('[axios error]', error.config?.url, error.message)
    return Promise.reject(error)
  }
)
