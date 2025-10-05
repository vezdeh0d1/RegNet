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
        class="card-wrap clickable-card"
        @click="onCardClick(card, $event)"
      >
        <ObjektCard
          :title="card.title"
          :subtitle="card.subtitle"
          :text="card.text"
          :maxWidth="360"
          :showBadges="false"
          :showMenu="false"
        />
      </div>
    </div>

    <ShowObjekt
      v-model="editOpen"
      :formular="editSchema"
      :filled="editEntry"
      :showGlobal="true"
      @submit="onEditSubmit"
      @cancel="onEditCancel"
    />
  </q-page>
</template>

<script setup>
import { ref, computed } from 'vue'
import ObjektCard from 'src/components/ObjektCard.vue'
import ShowObjekt from './ShowObjekt.vue'

import animalObjects   from 'src/assets/animal_objekt.json'
import formularsSchema from 'src/assets/animal_formulare.json'

defineOptions({ name: 'AdminTab2' })

/* ===== Suche ===== */
const search = ref('')
const norm = s => (s ?? '').toString().toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '')

/* ===== Daten ===== */
const formulars = ref(Array.isArray(formularsSchema) ? [...formularsSchema] : [])

const cards = computed(() =>
  formulars.value.map((f, idx) => ({
    id: f.formular_id || String(idx + 1),
    title: f.formular_name || `Formular ${idx + 1}`,
    subtitle: 'subtitle',
    text: 'Text'
  }))
)

/* Filtration */
const filteredCards = computed(() => {
  const q = norm(search.value)
  if (!q) return cards.value
  return cards.value.filter(c => norm(c.title).includes(q) || String(c.id).includes(q))
})

/* Dialog */
const editOpen = ref(false)
const selected = ref(null)
const selectedForm = ref(null)

const editSchema = ref(null)
const editEntry  = ref(null)

function openEdit (card) {
  selected.value = card
  selectedForm.value = formulars.value.find(f => (f.formular_id || '') === card.id) || null
  const filled = Array.isArray(animalObjects) ? animalObjects.find(o => (o.formular_id || '') === card.id) : null
  editSchema.value = selectedForm.value
  editEntry.value  = filled || null
  editOpen.value   = true
}

function onCardClick (card, e) {
  const interactive = e?.target?.closest?.(
    '.q-btn, .q-badge, .q-menu, .q-item, button, a, input, textarea, select, [role="button"]'
  )
  if (interactive) return
  openEdit(card)
}

function onEditSubmit ({ formularId, values, global }) {
  console.debug('submit:', { formularId, values, global })
  editOpen.value = false
}

function onEditCancel () { editOpen.value = false }
</script>

<style scoped>
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.clickable-card { cursor: pointer; }
.card-wrap { display: block; min-width: 0; }
</style>
