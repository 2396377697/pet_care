<template>
  <AdminShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">服务项目维护</p>
        <form class="form-grid" @submit.prevent="save">
          <input v-model="form.name" placeholder="服务名称" />
          <input v-model="form.description" placeholder="描述" />
          <input v-model="form.price" type="number" step="0.01" placeholder="价格" />
          <select v-model="form.inventoryItemId">
            <option value="">关联库存</option>
            <option v-for="item in inventory" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
          <input v-model="form.inventoryUsage" type="number" placeholder="每单耗材数量" />
          <input v-model="form.imageUrl" placeholder="图片 URL" />
          <button class="primary-button" type="submit">保存服务</button>
        </form>
      </article>
      <article class="panel-card">
        <p class="eyebrow">当前服务</p>
        <div v-for="item in services" :key="item.id" class="list-row">
          <div>
            <strong>{{ item.name }}</strong>
            <p>¥ {{ item.price }} · 耗材 {{ item.inventoryUsage || 0 }}</p>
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

const services = ref([])
const inventory = ref([])
const form = reactive({ name: '', description: '', price: '', inventoryItemId: '', inventoryUsage: '', imageUrl: '' })

async function load() {
  services.value = await unwrap(api.get('/api/admin/services'))
  inventory.value = await unwrap(api.get('/api/admin/inventory/items'))
}

async function save() {
  await unwrap(api.post('/api/admin/services', {
    ...form,
    price: Number(form.price),
    inventoryItemId: form.inventoryItemId ? Number(form.inventoryItemId) : null,
    inventoryUsage: form.inventoryUsage ? Number(form.inventoryUsage) : null
  }))
  Object.assign(form, { name: '', description: '', price: '', inventoryItemId: '', inventoryUsage: '', imageUrl: '' })
  await load()
}

onMounted(load)
</script>
