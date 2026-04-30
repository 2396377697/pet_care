<template>
  <AdminShell>
    <section class="panel-card">
      <p class="eyebrow">订单管理</p>
      <div v-for="item in orders" :key="item.id" class="order-card">
        <div class="list-row">
          <div>
            <strong>#{{ item.id }} {{ item.appointment.pet.name }}</strong>
            <p>{{ item.appointment.serviceItem.name }} · {{ item.status }}</p>
          </div>
          <span class="pill">¥ {{ item.totalAmount }}</span>
        </div>
        <div class="actions">
          <button class="ghost-button" @click="step(item.id, 'start')">开始服务</button>
          <button class="ghost-button" @click="step(item.id, 'payment')">待结算</button>
          <button class="primary-button" @click="finish(item.id)">完成订单</button>
        </div>
      </div>
    </section>
  </AdminShell>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import AdminShell from '../components/AdminShell.vue'
import { api, unwrap } from '../api'

const orders = ref([])

async function load() {
  orders.value = await unwrap(api.get('/api/admin/orders'))
}

async function step(id, action) {
  await unwrap(api.post(`/api/admin/orders/${id}/${action}`))
  await load()
}

async function finish(id) {
  await unwrap(api.post(`/api/admin/orders/${id}/finish`, {
    paymentMethod: 'ONSITE_CASH',
    paid: true,
    notes: '到店结算完成'
  }))
  await load()
}

onMounted(load)
</script>
