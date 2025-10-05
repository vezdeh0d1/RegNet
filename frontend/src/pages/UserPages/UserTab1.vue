<template>
  <q-page class="q-pa-md">
    <q-input
      v-model="search"
      type="search"
      dense
      rounded
      outlined
      clearable
      debounce="300"
      placeholder="Suchen…"
      aria-label="Suche"
      class="q-mb-md"
    >
      <template #prepend><q-icon name="search" /></template>
    </q-input>

    <div class="cards-grid q-mt-md">
      <div
        v-for="f in filtered"
        :key="f.formularId"
        class="card-wrap clickable-card"
        @click="openForm(f)"
      >
        <MeldeformularCard
          :title="f.formular_name"
          :subtitle="`ID: ${f.formularId}`"
          :text="(f.fields ? f.fields.map(x => x.feld_name).join(', ') : '')"
          :maxWidth="360"
          :showBadges="false"
          :showMenu="false"
        />
      </div>
    </div>

    <Meldeformular
      v-model="dialogOpen"
      :formular="selected"
      @submitted="onSubmitted"
    />
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { LocalStorage, useQuasar } from 'quasar'
import MeldeformularCard from 'src/components/MeldeformularCard.vue'
import Meldeformular from './Meldeformular.vue'

const $q = useQuasar()
const API_FORMULARE = '/api/formulare/all'

const search = ref('')
const list = ref([])
const dialogOpen = ref(false)
const selected = ref(null)

function authHeader () {
  let auth = LocalStorage.getItem('basicAuth')
  if (auth && !auth.startsWith('Basic ')) auth = 'Basic ' + auth
  return { Authorization: auth }
}

async function loadFormulare () {
  try {
    const res = await fetch(API_FORMULARE, { headers: authHeader() })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    list.value = (Array.isArray(data) ? data : [data]).map(f => ({
      ...f,
      fields: f.fields || f.textfelder || []
    }))
  } catch (e) {
    console.error(e)
    $q.notify({ type: 'negative', message: 'Fehler beim Laden der Formulare' })
  }
}

function openForm(f) {
  selected.value = f
  dialogOpen.value = true
}

function onSubmitted(ok) {
  dialogOpen.value = false
  if (ok) $q.notify({ type: 'positive', message: 'Objekt erfolgreich erstellt!' })
}

const filtered = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(f => f.formular_name.toLowerCase().includes(q))
})

onMounted(loadFormulare)
</script>

<style scoped>
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}
.clickable-card { cursor: pointer; }
</style>
