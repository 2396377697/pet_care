<template>
  <div class="client-shell">
    <header class="hero">
      <div>
        <p class="eyebrow">Pet Care Studio</p>
        <h1>宠物洗护预约</h1>
        <p>从预约、接单到服务完成，一条线走通。</p>
      </div>
      <button class="ghost-button" @click="handleLogout">退出</button>
    </header>

    <nav class="mobile-nav">
      <RouterLink v-for="item in items" :key="item.to" :to="item.to">{{ item.label }}</RouterLink>
    </nav>

    <main class="client-main">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { useRouter, RouterLink } from 'vue-router'
import { logout } from '../stores/auth'

const router = useRouter()
const items = [
  { label: '首页', to: '/client/home' },
  { label: '我的宠物', to: '/client/pets' },
  { label: '预约', to: '/client/appointments' },
  { label: '订单', to: '/client/orders' }
]

async function handleLogout() {
  await logout()
  router.push('/login')
}
</script>
