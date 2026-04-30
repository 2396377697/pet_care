<template>
  <ClientShell>
    <section class="section-grid">
      <article class="panel-card">
        <p class="eyebrow">新增宠物</p>
        <form class="form-grid" @submit.prevent="savePet">
          <input v-model="form.name" placeholder="名字" />
          <input v-model="form.type" placeholder="类型，如 Dog / Cat" />
          <input v-model="form.breed" placeholder="品种" />
          <input v-model="form.gender" placeholder="性别" />
          <input v-model="form.weightKg" type="number" step="0.1" placeholder="体重 kg" />
          <textarea v-model="form.notes" rows="3" placeholder="备注"></textarea>
          <button class="primary-button" type="submit">保存宠物</button>
        </form>
      </article>
      <article class="panel-card">
        <p class="eyebrow">我的宠物</p>
        <div v-for="pet in pets" :key="pet.id" class="list-row">
          <div>
            <strong>{{ pet.name }}</strong>
            <p>{{ pet.type }} · {{ pet.breed || '未填写品种' }}</p>
          </div>
          <button class="ghost-button" @click="removePet(pet.id)">删除</button>
        </div>
      </article>
    </section>
  </ClientShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import ClientShell from '../components/ClientShell.vue'
import { api, unwrap } from '../api'

const pets = ref([])
const form = reactive({ name: '', type: '', breed: '', gender: '', weightKg: '', notes: '' })

async function loadPets() {
  pets.value = await unwrap(api.get('/api/client/pets'))
}

async function savePet() {
  await unwrap(api.post('/api/client/pets', {
    ...form,
    weightKg: form.weightKg ? Number(form.weightKg) : null
  }))
  Object.assign(form, { name: '', type: '', breed: '', gender: '', weightKg: '', notes: '' })
  await loadPets()
}

async function removePet(id) {
  await unwrap(api.delete(`/api/client/pets/${id}`))
  await loadPets()
}

onMounted(loadPets)
</script>
