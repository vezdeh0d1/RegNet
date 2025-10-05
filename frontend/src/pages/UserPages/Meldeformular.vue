<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 720px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">
          {{ formular?.formular_name || formular?.name || 'Mein Formular' }}
        </div>
        <q-space />
        <q-btn flat round dense icon="close" @click="onCancel" />
      </q-card-section>

      <q-separator />

      <q-card-section class="q-pt-md">
        <div v-for="f in fields" :key="f.id" class="q-mb-md">
          <div class="text-body2 text-weight-medium q-mb-xs">{{ f.name }}</div>

          <q-input
            v-if="f.type === 'string'"
            v-model="form[f.id]"
            filled autocomplete="off"
            placeholder="Bitte eintippen"
            class="fullwidth-input big-input"
          />

          <q-input
            v-else-if="f.type === 'int'"
            v-model.number="form[f.id]"
            type="number" inputmode="numeric"
            filled step="1" placeholder="Zahl eingeben"
            class="fullwidth-input big-input"
          />

          <q-input
            v-else-if="f.type === 'date'"
            v-model="form[f.id]"
            type="date" filled
            class="fullwidth-input big-input"
          />

          <div v-else-if="f.type === 'boolean'">
            <q-toggle v-model="form[f.id]" size="lg" />
          </div>

          <q-banner v-else class="bg-grey-3 text-dark q-pa-sm">
            Unbekannter Typ: {{ f.type }}
          </q-banner>
        </div>
      </q-card-section>

      <q-separator />

      <q-card-actions align="center" class="q-pb-md">
        <q-btn
          color="dark" unelevated no-caps icon="check" label="Speichern"
          class="q-px-xl q-mx-sm"
          :loading="loading"
          :disable="loading"
          @click="onCreate"
        />
        <q-btn
          outline color="dark" no-caps icon="close" label="Abbrechen"
          class="q-px-xl q-mx-sm"
          :disable="loading"
          @click="onCancel"
        />
      </q-card-actions>
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

defineOptions({ name: 'MeldeformularDialog' })

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  formular:   { type: Object,  default: null },
  rows:       { type: Number,  default: 3 },
  loading:    { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'submit', 'cancel'])

const model = computed({
  get: () => props.modelValue,
  set: v  => emit('update:modelValue', v)
})

function toArr (maybe) {
  if (!maybe) return []
  if (Array.isArray(maybe)) return maybe
  if (typeof maybe === 'object') return Object.values(maybe)
  return []
}
function normType (t, fallback) {
  const x = String(t || '').toLowerCase()
  if (x === 'int' || x === 'integer' || x === 'number') return 'int'
  if (x === 'bool' || x === 'boolean') return 'boolean'
  if (x === 'date' || x === 'localdate' || x === 'iso-date') return 'date'
  return fallback || 'string'
}

const fields = computed(() => {
  const f = props.formular
  if (f) {
    const mapItems = (list, fallbackType) =>
      toArr(list).map(x => ({
        id: x.feld_id ?? x.id,
        name: x.feld_name ?? x.name ?? '(ohne Name)',
        type: normType(x.type, fallbackType),
      }))
    return [
      ...mapItems(f.textfelder,  'string'),
      ...mapItems(f.zahlfelder,  'int'),
      ...mapItems(f.datumfelder, 'date'),
      ...mapItems(f.boolfelder,  'boolean'),
    ].sort((a,b) => (String(a.id) > String(b.id) ? 1 : -1))
  }
  const n = Math.max(1, props.rows | 0)
  return Array.from({ length: n }, (_, i) => ({ id: `row-${i+1}`, name: `Feld ${i+1}`, type: 'string' }))
})

const form = ref({})
const isGlobal = ref(false)

function resetForm () {
  const init = {}
  for (const f of fields.value) {
    init[f.id] =
      f.type === 'boolean' ? false :
      f.type === 'int'     ? null  :
      '' // string/date
  }
  form.value = init
  isGlobal.value = false
}

watch(() => props.formular, resetForm, { immediate: true })
watch(() => model.value, (open) => { if (open) resetForm() })

function onCancel () {
  emit('cancel')
  model.value = false
}

function onCreate () {
  emit('submit', {
    formularId: props.formular?.formularID ?? props.formular?.formularId ?? props.formular?.formular_id ?? null,
    values: { ...form.value },
    global: isGlobal.value,
  })
  model.value = false
}
</script>

<style scoped>
.fullwidth-input { width: 100%; }
.big-input :deep(.q-field__control) { min-height: 56px; }
.big-input :deep(.q-field__native)  { font-size: 16px; line-height: 1.4; }
.big-input :deep(.q-field__label)   { font-size: 14px; }
@media (max-width: 599px) {
  .big-input :deep(.q-field__control) { min-height: 52px; }
}
</style>
