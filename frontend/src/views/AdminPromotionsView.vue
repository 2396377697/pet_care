<template>
  <AdminShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">营销活动</p>
        <form class="form-grid" @submit.prevent="save">
          <input v-model="form.name" placeholder="活动名称" />
          <input v-model="form.description" placeholder="描述" />
          <input v-model="form.discountAmount" type="number" step="0.01" placeholder="优惠金额" />
          <input v-model="form.startDate" type="date" />
          <input v-model="form.endDate" type="date" />
          <select v-model="form.status">
            <option value="DRAFT">草稿</option>
            <option value="ONLINE">上线</option>
            <option value="OFFLINE">下线</option>
          </select>
          <button class="primary-button" type="submit">保存活动</button>
        </form>
      </article>
      <article class="panel-card">
        <p class="eyebrow">活动列表</p>
        <div v-for="item in promotions" :key="item.id" class="list-row">
          <div>
            <strong>{{ item.name }}</strong>
            <p>{{ item.status }} · 立减 {{ item.discountAmount }}</p>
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

const promotions = ref([])
const form = reactive({ name: '', description: '', discountAmount: '', startDate: '', endDate: '', status: 'ONLINE' })

async function load() {
  promotions.value = await unwrap(api.get('/api/admin/promotions'))
}

async function save() {
  await unwrap(api.post('/api/admin/promotions', {
    ...form,
    discountAmount: Number(form.discountAmount)
  }))
  Object.assign(form, { name: '', description: '', discountAmount: '', startDate: '', endDate: '', status: 'ONLINE' })
  await load()
}

onMounted(load)
</script>
