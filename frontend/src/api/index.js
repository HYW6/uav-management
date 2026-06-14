import axios from 'axios'

export const api = axios.create({
  baseURL: '',
  withCredentials: true
})

// 状态：全局共享当前用户信息
export const authState = {
  user: null,
  checked: false
}

export async function checkAuth() {
  try {
    const res = await api.get('/api/current-user')
    if (res.data.code === 0) {
      authState.user = res.data.data
      authState.checked = true
      return true
    }
  } catch (e) { /* 未登录 */ }
  authState.user = null
  authState.checked = true
  return false
}

export async function login(username, password) {
  const res = await api.post('/api/login', { username, password })
  if (res.data.code === 0) {
    authState.user = res.data.data
    return res.data
  }
  throw new Error(res.data.msg)
}

export async function logout() {
  await api.post('/api/logout')
  authState.user = null
}
