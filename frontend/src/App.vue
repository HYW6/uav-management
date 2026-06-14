<template>
  <div id="app">
    <nav v-if="authState.user" class="navbar navbar-dark bg-dark">
      <div class="container">
        <span class="navbar-brand">无人机信息管理</span>
        <div class="ml-auto">
          <span class="navbar-text mr-3">{{ authState.user.userName }}</span>
          <button class="btn btn-outline-light btn-sm" @click="doLogout">退出</button>
        </div>
      </div>
    </nav>
    <router-view />
  </div>
</template>

<script>
import { authState, logout } from './api'

export default {
  name: 'App',
  data() {
    return { authState }
  },
  methods: {
    async doLogout() {
      await logout()
      this.$router.push('/login')
    }
  }
}
</script>

<style>
body { background: #f5f5f5; }
.navbar { margin-bottom: 20px; }
</style>
