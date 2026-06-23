import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
})

api.interceptors.request.use((config) => {
  const session = JSON.parse(localStorage.getItem('bmp-session') || '{}')
  if (session.token) {
    config.headers.Authorization = `Bearer ${session.token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const session = JSON.parse(localStorage.getItem('bmp-session') || '{}')
    if (error.response?.status === 403 || error.response?.status === 401) {
      if (session.refreshToken && !originalRequest._retry && !originalRequest.url?.includes('/auth/refresh')) {
        originalRequest._retry = true
        const refreshResponse = await axios.post(`${api.defaults.baseURL}/auth/refresh`, {
          refreshToken: session.refreshToken,
        })
        localStorage.setItem('bmp-session', JSON.stringify(refreshResponse.data))
        originalRequest.headers.Authorization = `Bearer ${refreshResponse.data.token}`
        return api(originalRequest)
      }
    }
    return Promise.reject(error)
  },
)

export default api
