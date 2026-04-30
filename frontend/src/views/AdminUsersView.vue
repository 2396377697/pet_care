<template>
  <AdminShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">新增员工/管理员</p>
        <form class="form-grid" @submit.prevent="save">
          <input v-model="form.username" placeholder="用户名" />
          <input v-model="form.password" type="password" placeholder="密码" />
          <input v-model="form.displayName" placeholder="姓名" />
          <input v-model="form.phone" placeholder="手机号" />
          <input v-model="form.email" placeholder="邮箱" />
          <select v-model="form.role">
            <option value="STAFF">员工</option>
            <option value="ADMIN">管理员</option>
          </select>
          <button class="primary-button" type="submit">保存账号</button>
        </form>
      </article>
      <article class="panel-card">
        <p class="eyebrow">系统用户</p>
        <div v-for="item in users" :key="item.id" class="list-row">
          <div>
            <strong>{{ item.displayName }}</strong>
            <p>{{ item.username }} · {{ item.role }}</p>
          </div>
        </div>
      </article>
    </section>
  </AdminShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AdminShell from '../components/AdminShell.vue'
import { api, unwrap } from '../api'

const users = ref([])
const form = reactive({ username: '', password: '', displayName: '', phone: '', email: '', role: 'STAFF' })

async function load() {
  users.value = await unwrap(api.get('/api/admin/users'))
}

async function save() {
  await unwrap(api.post('/api/admin/users', form))
  Object.assign(form, { username: '', password: '', displayName: '', phone: '', email: '', role: 'STAFF' })
  await load()
}

onMounted(load)
</script>
