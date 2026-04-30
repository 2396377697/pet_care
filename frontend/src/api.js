import axios from 'axios'

export const api = axios.create({
  baseURL: '/',
  withCredentials: true
})

export async function unwrap(promise) {
  const { data } = await promise
  if (!data.success) {
    throw new Error(data.message || '请求失败')
  }
  return data.data
}
