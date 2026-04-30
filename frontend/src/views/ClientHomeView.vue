<template>
  <ClientShell>
    <section class="section-grid">
      <article class="wide-card">
        <p class="eyebrow">今日推荐</p>
        <h2>给毛孩子安排一次舒服的洗护</h2>
        <p>预约、进度、订单都在同一个账户里查看。</p>
      </article>
      <article class="wide-card">
        <p class="eyebrow">当前活动</p>
        <div v-for="promotion in home.promotions" :key="promotion.id" class="list-row">
          <strong>{{ promotion.name }}</strong>
          <span>立减 {{ promotion.discountAmount }}</span>
        </div>
      </article>
    </section>

    <section class="card-grid">
      <article v-for="service in home.services" :key="service.id" class="service-card">
        <img :src="service.imageUrl" :alt="service.name" />
        <div>
          <h3>{{ service.name }}</h3>
          <p>{{ service.description }}</p>
        </div>
        <strong>¥ {{ service.price }}</strong>
      </article>
    </section>
  </ClientShell>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import ClientShell from '../components/ClientShell.vue'
import { api, unwrap } from '../api'

const home = reactive({ services: [], promotions: [] })

onMounted(async () => {
  const data = await unwrap(api.get('/api/public/home'))
  home.services = data.services
  home.promotions = data.promotions
})
</script>
