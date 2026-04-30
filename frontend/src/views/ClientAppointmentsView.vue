<template>
  <ClientShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">创建预约</p>
        <form class="form-grid" @submit.prevent="saveAppointment">
          <select v-model="form.petId">
            <option disabled value="">选择宠物</option>
            <option v-for="pet in pets" :key="pet.id" :value="pet.id">{{ pet.name }}</option>
          </select>
          <select v-model="form.serviceItemId">
            <option disabled value="">选择服务</option>
            <option v-for="item in home.services" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
          <select v-model="form.promotionId">
            <option value="">不使用活动</option>
            <option v-for="item in home.promotions" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
          <input v-model="form.appointmentTime" :min="minAppointmentTime" type="datetime-local" />
          <textarea v-model="form.notes" rows="3" placeholder="备注"></textarea>
          <button class="primary-button" type="submit">提交预约</button>
        </form>
        <p v-if="message" class="message">{{ message }}</p>
      </article>
      <article class="panel-card">
        <p class="eyebrow">预约记录</p>
        <div v-for="item in appointments" :key="item.id" class="list-row">
          <div>
            <strong>{{ item.pet.name }} · {{ item.serviceItem.name }}</strong>
            <p>{{ formatTime(item.appointmentTime) }} · {{ formatStatus(item.status) }}</p>
          </div>
          <button class="ghost-button" @click="cancel(item.id)">取消</button>
        </div>
        <p v-if="appointments.length === 0" class="empty-state">还没有预约记录，提交后会显示在这里。</p>
      </article>
    </section>
  </ClientShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import ClientShell from '../components/ClientShell.vue'
import { api, unwrap } from '../api'

const pets = ref([])
const home = reactive({ services: [], promotions: [] })
const appointments = ref([])
const form = reactive({ petId: '', serviceItemId: '', promotionId: '', appointmentTime: '', notes: '' })
const message = ref('')
const minAppointmentTime = ref('')

function formatTime(value) {
  return new Date(value).toLocaleString()
}

function formatStatus(status) {
  const labels = {
    PENDING_CONFIRMATION: '待确认',
    CONFIRMED: '已确认',
    ARRIVED: '已到店',
    CANCELLED: '已取消',
    COMPLETED: '已完成'
  }
  return labels[status] || status
}

async function bootstrap() {
  minAppointmentTime.value = getMinAppointmentTime()
  pets.value = await unwrap(api.get('/api/client/pets'))
  appointments.value = await unwrap(api.get('/api/client/appointments'))
  const data = await unwrap(api.get('/api/public/home'))
  home.services = data.services
  home.promotions = data.promotions
}

function getMinAppointmentTime() {
  const now = new Date(Date.now() + 5 * 60 * 1000)
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day}T${hours}:${minutes}`
}

async function saveAppointment() {
  try {
    message.value = ''
    await unwrap(api.post('/api/client/appointments', {
      ...form,
      petId: Number(form.petId),
      serviceItemId: Number(form.serviceItemId),
      promotionId: form.promotionId ? Number(form.promotionId) : null,
      appointmentTime: `${form.appointmentTime}:00`
    }))
    Object.assign(form, { petId: '', serviceItemId: '', promotionId: '', appointmentTime: '', notes: '' })
    appointments.value = await unwrap(api.get('/api/client/appointments'))
    message.value = '预约提交成功'
  } catch (error) {
    message.value = error.message
  }
}

async function cancel(id) {
  try {
    message.value = ''
    await unwrap(api.post(`/api/client/appointments/${id}/cancel`))
    appointments.value = await unwrap(api.get('/api/client/appointments'))
  } catch (error) {
    message.value = error.message
  }
}

onMounted(bootstrap)
</script>
