<template>
  <div class="container">
    <div class="login-box">
      <div class="card">
        <div class="card-header text-center" style="background:#337ab7;color:#fff;font-size:18px;">
          无人机管理系统
        </div>
        <div class="card-body">
          <div v-if="error" class="alert alert-danger">{{ error }}</div>
          <form @submit.prevent="doLogin">
            <div class="form-group">
              <input v-model="username" type="text" class="form-control"
                     placeholder="账号" required autofocus>
            </div>
            <div class="form-group">
              <input v-model="password" type="password" class="form-control"
                     placeholder="密码" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
              {{ loading ? '登录中...' : '登 录' }}
            </button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '../api'

export default {
  data() {
    return {
      username: '',
      password: '',
      error: '',
      loading: false
    }
  },
  methods: {
    async doLogin() {
      this.error = ''
      this.loading = true
      try {
        await login(this.username, this.password)
        this.$router.push('/uav/list')
      } catch (e) {
        this.error = e.message
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-box { max-width: 400px; margin: 120px auto; }
</style>
