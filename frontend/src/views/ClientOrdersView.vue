<template>
  <ClientShell>
    <section class="panel-card">
      <p class="eyebrow">服务订单</p>
      <div v-for="item in orders" :key="item.id" class="order-card">
        <div class="list-row">
          <div>
            <strong>#{{ item.id }} {{ item.appointment.pet.name }}</strong>
            <p>{{ item.appointment.serviceItem.name }} · {{ item.status }}</p>
          </div>
          <span class="pill">¥ {{ item.totalAmount }}</span>
        </div>
        <p>{{ item.notes || '暂无备注' }}</p>
      </div>
    </section>
  </ClientShell>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import ClientShell from '../components/ClientShell.vue'
import { api, unwrap } from '../api'

const orders = ref([])

onMounted(async () => {
  orders.value = await unwrap(api.get('/api/client/orders'))
})
</script>
