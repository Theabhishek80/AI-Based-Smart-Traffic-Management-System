import axios from 'axios'

const baseURL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api').replace(/\/+$/, '')

const api = axios.create({
  baseURL,
  timeout: 130000,
  headers: { Accept: 'application/json' }
})

export default api
