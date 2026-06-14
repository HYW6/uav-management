<template>
  <div class="container" style="margin-top:30px;">
    <h2>编辑无人机</h2>
    <hr>
    <div v-if="loading" class="text-center text-muted">加载中...</div>

    <form v-else @submit.prevent="submit">
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">注册编号</label>
        <div class="col-sm-6">
          <input v-model="form.uavCode" class="form-control" required>
        </div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">型号</label>
        <div class="col-sm-6">
          <input v-model="form.model" class="form-control" required>
        </div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">制造商</label>
        <div class="col-sm-6"><input v-model="form.manufacturer" class="form-control"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">最大载重(kg)</label>
        <div class="col-sm-6"><input v-model.number="form.maxPayload" class="form-control" type="number" step="0.01"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">最大高度(m)</label>
        <div class="col-sm-6"><input v-model.number="form.maxAltitude" class="form-control" type="number"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">续航(min)</label>
        <div class="col-sm-6"><input v-model.number="form.maxFlightTime" class="form-control" type="number"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">最大速度(m/s)</label>
        <div class="col-sm-6"><input v-model.number="form.maxSpeed" class="form-control" type="number" step="0.01"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">翼展(cm)</label>
        <div class="col-sm-6"><input v-model.number="form.wingspan" class="form-control" type="number" step="0.01"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">自重(kg)</label>
        <div class="col-sm-6"><input v-model.number="form.weight" class="form-control" type="number" step="0.001"></div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">状态</label>
        <div class="col-sm-6">
          <select v-model.number="form.status" class="form-control">
            <option :value="1">正常</option>
            <option :value="0">停用</option>
          </select>
        </div>
      </div>
      <div class="form-group row">
        <label class="col-sm-2 col-form-label">备注</label>
        <div class="col-sm-6"><textarea v-model="form.remark" class="form-control" rows="3"></textarea></div>
      </div>

      <div v-if="error" class="alert alert-danger col-sm-8 offset-sm-2">{{ error }}</div>

      <div class="form-group row">
        <div class="offset-sm-2 col-sm-6">
          <button class="btn btn-primary" :disabled="saving">保存修改</button>
          <router-link to="/uav/list" class="btn btn-secondary ml-1">返回</router-link>
        </div>
      </div>
    </form>
  </div>
</template>

<script>
import { api } from '../api'

export default {
  data() {
    return {
      form: {
        uavCode: '', model: '', manufacturer: '',
        maxPayload: null, maxAltitude: null, maxFlightTime: null,
        maxSpeed: null, wingspan: null, weight: null,
        status: 1, remark: ''
      },
      error: '',
      loading: true,
      saving: false
    }
  },
  methods: {
    async fetch() {
      try {
        const res = await api.get('/api/uav/' + this.$route.params.id)
        if (res.data.code === 0 && res.data.data) {
          const u = res.data.data
          this.form = {
            uavCode: u.uavCode, model: u.model, manufacturer: u.manufacturer || '',
            maxPayload: u.maxPayload, maxAltitude: u.maxAltitude,
            maxFlightTime: u.maxFlightTime, maxSpeed: u.maxSpeed,
            wingspan: u.wingspan, weight: u.weight,
            status: u.status, remark: u.remark || ''
          }
        } else {
          this.error = '无人机不存在'
        }
      } catch (e) {
        this.error = '加载失败'
      } finally {
        this.loading = false
      }
    },
    async submit() {
      this.error = ''
      this.saving = true
      try {
        const res = await api.put('/api/uav/' + this.$route.params.id, this.form)
        if (res.data.code === 0) {
          this.$router.push('/uav/list')
        } else {
          this.error = res.data.msg
        }
      } catch (e) {
        this.error = '保存失败'
      } finally {
        this.saving = false
      }
    }
  },
  mounted() {
    this.fetch()
  }
}
</script>
