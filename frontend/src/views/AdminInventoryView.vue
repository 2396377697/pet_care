<template>
  <AdminShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">库存商品</p>
        <form class="form-grid" @submit.prevent="saveItem">
          <input v-model="form.name" placeholder="名称" />
          <input v-model="form.category" placeholder="分类" />
          <input v-model="form.stock" type="number" placeholder="库存" />
          <input v-model="form.lowStockThreshold" type="number" placeholder="预警阈值" />
          <input v-model="form.unit" placeholder="单位" />
          <select v-model="form.status">
            <option value="ENABLED">启用</option>
            <option value="DISABLED">停用</option>
          </select>
          <button class="primary-button" type="submit">保存库存</button>
        </form>
      </article>
      <article class="panel-card">
        <p class="eyebrow">出入库</p>
        <form class="form-grid" @submit.prevent="adjust">
          <select v-model="adjustForm.itemId">
            <option disabled value="">选择库存项</option>
            <option v-for="item in items" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
          <select v-model="adjustForm.type">
            <option value="IN">入库</option>
            <option value="OUT">出库</option>
          </select>
          <input v-model="adjustForm.quantity" type="number" placeholder="数量" />
          <input v-model="adjustForm.reason" placeholder="原因" />
          <button class="primary-button" type="submit">提交调整</button>
        </form>
      </article>
    </section>

    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">库存列表</p>
        <div v-for="item in items" :key="item.id" class="list-row">
          <strong>{{ item.name }}</strong>
          <span>{{ item.stock }} {{ item.unit }}</span>
        </div>
      </article>
      <article class="panel-card">
        <p class="eyebrow">最近流水</p>
        <div v-for="item in transactions" :key="item.id" class="list-row">
          <strong>{{ item.inventoryItemName }}</strong>
          <span>{{ item.type }} {{ item.quantity }}</span>
        </div>
      </article>
    </section>
  </AdminShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AdminShell from '../components/AdminShell.vue'
import { api, unwrap } from '../api'

const items = ref([])
const transactions = ref([])
const form = reactive({ name: '', category: '', stock: '', lowStockThreshold: '', unit: '', status: 'ENABLED' })
const adjustForm = reactive({ itemId: '', type: 'IN', quantity: '', reason: '' })

async function load() {
  items.value = await unwrap(api.get('/api/admin/inventory/items'))
  transactions.value = await unwrap(api.get('/api/admin/inventory/transactions'))
}

async function saveItem() {
  await unwrap(api.post('/api/admin/inventory/items', {
    ...form,
    stock: Number(form.stock),
    lowStockThreshold: Number(form.lowStockThreshold)
  }))
  Object.assign(form, { name: '', category: '', stock: '', lowStockThreshold: '', unit: '', status: 'ENABLED' })
  await load()
}

async function adjust() {
  await unwrap(api.post('/api/admin/inventory/adjust', {
    ...adjustForm,
    itemId: Number(adjustForm.itemId),
    quantity: Number(adjustForm.quantity)
  }))
  Object.assign(adjustForm, { itemId: '', type: 'IN', quantity: '', reason: '' })
  await load()
}

onMounted(load)
</script>
