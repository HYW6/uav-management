<template>
  <div class="container">
    <div class="card mb-3">
      <div class="card-body">
        <div class="row">
          <div class="col-md-8">
            <div class="form-inline">
              <input v-model="keyword" class="form-control mr-2" placeholder="按型号搜索">
              <button class="btn btn-primary mr-1" @click="search">搜索</button>
              <button class="btn btn-secondary mr-1" @click="reset">重置</button>
              <router-link to="/uav/add" class="btn btn-success">+ 手动录入</router-link>
            </div>
          </div>
          <div class="col-md-4 text-right">
            <div class="form-inline justify-content-end">
              <input v-model.number="aiCount" class="form-control mr-1"
                     type="number" style="width:60px" min="1" max="20">
              <button class="btn btn-warning" @click="aiGenerate" :disabled="aiLoading">
                {{ aiLoading ? '生成中...' : 'AI 批量生成' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="msg" class="alert alert-success">{{ msg }}</div>

    <div class="card">
      <div class="card-header">
        无人机列表
        <span class="badge badge-light float-right">{{ total }} 架</span>
      </div>
      <table class="table table-bordered table-hover mb-0">
        <thead>
          <tr>
            <th>ID</th><th>注册编号</th><th>型号</th><th>制造商</th>
            <th>最大载重(kg)</th><th>最大高度(m)</th><th>续航(min)</th>
            <th>最大速度(m/s)</th><th>翼展(cm)</th><th>自重(kg)</th>
            <th>状态</th><th>来源</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in pagedUavs" :key="u.id">
            <td>{{ u.id }}</td>
            <td>{{ u.uavCode }}</td>
            <td>{{ u.model }}</td>
            <td>{{ u.manufacturer }}</td>
            <td>{{ u.maxPayload }}</td>
            <td>{{ u.maxAltitude }}</td>
            <td>{{ u.maxFlightTime }}</td>
            <td>{{ u.maxSpeed }}</td>
            <td>{{ u.wingspan }}</td>
            <td>{{ u.weight }}</td>
            <td>
              <span class="badge" :class="u.status===1?'badge-success':'badge-danger'">
                {{ u.status===1?'正常':'停用' }}
              </span>
            </td>
            <td>
              <span class="badge" :class="u.aiGenerated===1?'badge-warning':'badge-info'">
                {{ u.aiGenerated===1?'AI生成':'手动' }}
              </span>
            </td>
            <td>
              <router-link :to="'/uav/edit/' + u.id" class="btn btn-sm btn-primary">编辑</router-link>
              <button class="btn btn-sm btn-danger" @click="del(u.id)">删除</button>
            </td>
          </tr>
          <tr v-if="pagedUavs.length === 0">
            <td colspan="13" class="text-center text-muted">暂无数据</td>
          </tr>
        </tbody>
      </table>

      <div v-if="totalPages > 1" class="card-body" style="text-align:center">
        <ul class="pagination justify-content-center mb-0">
          <li class="page-item" :class="{disabled: pageNum === 1}">
            <a class="page-link" href="#" @click.prevent="goPage(pageNum - 1)">&laquo;</a>
          </li>
          <li v-for="p in pages" :key="p" class="page-item" :class="{active: p === pageNum}">
            <a class="page-link" href="#" @click.prevent="goPage(p)">{{ p }}</a>
          </li>
          <li class="page-item" :class="{disabled: pageNum === totalPages}">
            <a class="page-link" href="#" @click.prevent="goPage(pageNum + 1)">&raquo;</a>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from '../api'

export default {
  data() {
    return {
      uavs: [], keyword: '', msg: '', aiCount: 5, aiLoading: false,
      pageNum: 1, pageSize: 10
    }
  },
  computed: {
    filteredUavs() {
      if (!this.keyword) return this.uavs
      const kw = this.keyword.toLowerCase()
      return this.uavs.filter(u => u.model && u.model.toLowerCase().includes(kw))
    },
    total() { return this.filteredUavs.length },
    totalPages() { return Math.max(1, Math.ceil(this.total / this.pageSize)) },
    pages() {
      const ps = []
      for (let i = 1; i <= this.totalPages; i++) ps.push(i)
      return ps
    },
    pagedUavs() {
      const start = (this.pageNum - 1) * this.pageSize
      return this.filteredUavs.slice(start, start + this.pageSize)
    }
  },
  methods: {
    async fetchAll() {
      const res = await api.get('/api/uav')
      if (res.data.code === 0) this.uavs = res.data.data || []
    },
    search() { this.pageNum = 1 },
    reset() { this.keyword = ''; this.pageNum = 1 },
    goPage(p) { if (p >= 1 && p <= this.totalPages) this.pageNum = p },
    async aiGenerate() {
      this.aiLoading = true
      try {
        const res = await api.post('/api/uav/ai-generate?count=' + this.aiCount)
        if (res.data.code === 0) {
          this.msg = res.data.msg
          await this.fetchAll()
          setTimeout(() => this.msg = '', 3000)
        }
      } finally {
        this.aiLoading = false
      }
    },
    async del(id) {
      if (!confirm('确认删除？')) return
      const res = await api.delete('/api/uav/' + id)
      if (res.data.code === 0) {
        this.msg = '删除成功'
        await this.fetchAll()
        setTimeout(() => this.msg = '', 3000)
      }
    }
  },
  async mounted() {
    await this.fetchAll()
  }
}
</script>
