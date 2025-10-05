<template>
  <q-page class="q-pa-md">
    <!-- Suchleiste -->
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
        v-for="card in filteredCards"
        :key="card.id"
        class="card-wrap"
      >
        <MeldeformularCard
          :title="card.title"
          :subtitle="card.subtitle"
          :text="card.text"
          :maxWidth="360"
          :showBadges="false"
          :showMenu="true"
          changeLabel="Bearbeiten"
          removeLabel="Löschen"
          @change="openEdit(card)"
          @remove="removeCard(card)"
        />
      </div>
    </div>

    <EditFormDialog
      v-model="editOpen"
      :formular="editSchema"
      :filled="editEntry"
      :showGlobal="false"
      @submit="onEditSubmit"
      @cancel="onEditCancel"
    />
  </q-page>
</template>

<script setup>
import { ref, computed } from 'vue'
import MeldeformularCard from 'src/components/ObjektCard.vue'
import EditFormDialog from './EditFormDialog.vue'

import animalObjects   from 'src/assets/animal_objekt.json'
import formularsSchema from 'src/assets/animal_formulare.json'

defineOptions({ name: 'UserTab2' })

/* ==== Suche ==== */
const search = ref('')
const norm = s =>
  (s ?? '')
    .toString()
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')

/* ==== Daten ==== */
const objects    = ref(Array.isArray(animalObjects) ? [...animalObjects] : [])
const schemaList = Array.isArray(formularsSchema) ? formularsSchema : []

function firstNonEmptyValue (obj) {
  if (!obj) return ''
  for (const v of Object.values(obj)) if (v != null && String(v).trim()) return String(v)
  return ''
}
function getTierartFromGroups (entry) {
  const tf = Array.isArray(entry?.textfelder) ? entry.textfelder : []
  const exact = tf.find(x => x.feld_name === 'Tierart')
  if (exact && String(exact.value ?? '').trim()) return String(exact.value)
  const first = tf.find(x => String(x.value ?? '').trim())
  return first ? String(first.value) : ''
}
function getTitle (entry) {
  if (entry?.values_by_name && typeof entry.values_by_name === 'object') {
    return entry.values_by_name['Tierart']
      || firstNonEmptyValue(entry.values_by_name)
      || entry.formular_name
      || 'Mein Antrag'
  }
  return getTierartFromGroups(entry) || entry.formular_name || 'Mein Antrag'
}

const cards = computed(() =>
  objects.value.map((obj, idx) => ({
    id: obj.formular_id || obj.id || String(idx + 1),
    title: getTitle(obj),
    subtitle: obj.formular_name || 'subtitle',
    text: 'Text'
  }))
)

const filteredCards = computed(() => {
  const q = norm(search.value)
  if (!q) return cards.value
  return cards.value.filter(c =>
    norm(c.title).includes(q) ||
    norm(c.subtitle).includes(q) ||
    String(c.id).includes(q)
  )
})

/* ==== Dialog ==== */
const editOpen   = ref(false)
const editEntry  = ref(null)
const editSchema = ref(null)

function openEdit (card) {
  const entry  = objects.value.find(o => (o.formular_id || o.id) === card.id) || null
  const schema = schemaList.find(s => String(s.formular_id || '') === String(card.id)) || null
  editEntry.value  = entry
  editSchema.value = schema
  editOpen.value   = true
}
function onEditSubmit () { editOpen.value = false }
function onEditCancel () { editOpen.value = false }

function removeCard (card) {
  objects.value = objects.value.filter(o => (o.formular_id || o.id) !== card.id)
}
</script>

<style scoped>
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}
.card-wrap { display: block; min-width: 0; }
</style>
