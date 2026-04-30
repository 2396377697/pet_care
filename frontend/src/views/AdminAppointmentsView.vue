<template>
  <AdminShell>
    <section class="panel-card">
      <p class="eyebrow">预约管理</p>
      <div v-for="item in appointments" :key="item.id" class="order-card">
        <div class="list-row">
          <div>
            <strong>{{ item.customer.displayName }} · {{ item.pet.name }}</strong>
            <p>{{ item.serviceItem.name }} · {{ formatTime(item.appointmentTime) }}</p>
          </div>
          <span class="pill">{{ item.status }}</span>
        </div>
        <div class="actions">
          <button class="ghost-button" @click="act(item.id, 'confirm')">确认</button>
          <button class="ghost-button" @click="act(item.id, 'arrive')">到店</button>
          <button class="primary-button" @click="createOrder(item.id)">转订单</button>
        </div>
      </div>
    </section>
  </AdminShell>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import AdminShell from '../components/AdminShell.vue'
import { api, unwrap } from '../api'

const appointments = ref([])

function formatTime(value) {
  return new Date(value).toLocaleString()
}

async function load() {
  appointments.value = await unwrap(api.get('/api/admin/appointments'))
}

async function act(id, action) {
  await unwrap(api.post(`/api/admin/appointments/${id}/${action}`))
  await load()
}

async function createOrder(id) {
  await unwrap(api.post('/api/admin/orders', { appointmentId: id, notes: '门店接单' }))
  await load()
}

onMounted(load)
</script>
