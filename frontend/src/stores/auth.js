import { reactive } from 'vue'
import { api, unwrap } from '../api'

export const authState = reactive({
  user: null,
  ready: false
})

export async function hydrateAuth() {
  try {
    authState.user = await unwrap(api.get('/api/auth/me'))
  } catch {
    authState.user = null
  } finally {
    authState.ready = true
  }
}

export async function login(form) {
  authState.user = await unwrap(api.post('/api/auth/login', form))
}

export async function register(form) {
  await unwrap(api.post('/api/auth/register', form))
}

export async function logout() {
  await unwrap(api.post('/api/auth/logout'))
  authState.user = null
}
