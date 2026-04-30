<template>
  <AdminShell>
    <section class="stats-grid">
      <article class="stat-card">
        <span>今日预约</span>
        <strong>{{ dashboard.todayAppointments }}</strong>
      </article>
      <article class="stat-card">
        <span>今日订单</span>
        <strong>{{ dashboard.todayOrders }}</strong>
      </article>
      <article class="stat-card">
        <span>今日营收</span>
        <strong>¥ {{ dashboard.todayRevenue }}</strong>
      </article>
      <article class="stat-card">
        <span>活动使用</span>
        <strong>{{ dashboard.promotionUsageCount }}</strong>
      </article>
    </section>

    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">热门服务</p>
        <div v-for="item in dashboard.hotServices" :key="item" class="list-row">
          <strong>{{ item }}</strong>
        </div>
      </article>
      <article class="panel-card">
        <p class="eyebrow">低库存提醒</p>
        <div v-for="item in dashboard.lowStockItems" :key="item.id" class="list-row">
          <strong>{{ item.name }}</strong>
          <span>{{ item.stock }}</span>
        </div>
      </article>
    </section>
  </AdminShell>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import AdminShell from '../components/AdminShell.vue'
import { api, unwrap } from '../api'

const dashboard = reactive({
  todayAppointments: 0,
  todayOrders: 0,
  todayRevenue: 0,
  hotServices: [],
  lowStockItems: [],
  promotionUsageCount: 0
})

onMounted(async () => {
  Object.assign(dashboard, await unwrap(api.get('/api/admin/dashboard')))
})
</script>
