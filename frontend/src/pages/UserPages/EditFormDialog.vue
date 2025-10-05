<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 720px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">
          {{ formular?.formular_name || 'Mein Formular' }}
        </div>
        <q-space />
        <q-btn flat round dense icon="close" @click="onCancel" />
      </q-card-section>

      <q-separator />

      <q-card-section class="q-pt-md">
        <div
          v-for="f in fields"
          :key="f.id"
          class="q-mb-md"
        >
          <div class="text-body2 text-weight-medium q-mb-xs">
            {{ f.name }}
          </div>

          <!-- string -->
          <q-input
            v-if="f.type === 'string'"
            v-model="form[f.id]"
            filled
            autocomplete="off"
            :placeholder="'Bitte eintippen'"
            class="fullwidth-input big-input"
          />

          <!-- int -->
          <q-input
            v-else-if="f.type === 'int'"
            v-model.number="form[f.id]"
            type="number"
            inputmode="numeric"
            filled
            :step="1"
            :placeholder="'Zahl eingeben'"
            class="fullwidth-input big-input"
          />

          <!-- date -->
          <q-input
            v-else-if="f.type === 'date'"
            v-model="form[f.id]"
            type="date"
            filled
            class="fullwidth-input big-input"
          />

          <!-- boolean -->
          <div v-else-if="f.type === 'boolean'">
            <q-toggle v-model="form[f.id]" size="lg" />
          </div>

          <q-banner v-else class="bg-grey-3 text-dark q-pa-sm">
            Unbekannter Typ: {{ f.type }}
          </q-banner>
        </div>

        <div class="q-mt-md" v-if="showGlobal">
          <div class="text-body2 text-weight-medium q-mb-xs">Global?</div>
          <q-toggle v-model="isGlobal" size="lg" />
        </div>
      </q-card-section>

      <q-separator />

      <q-card-actions align="right" class="q-pb-md">
        <q-btn flat label="ABBRECHEN" @click="onCancel" />
        <q-btn color="primary" label="SPEICHERN" @click="onSave" />
      </q-card-actions>
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

defineOptions({ name: 'EditFormDialog' })

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  formular:   { type: Object,  default: null  },
  filled:     { type: Object,  default: null  },
  showGlobal: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'submit', 'cancel'])

const model = computed({
  get: () => props.modelValue,
  set: v  => emit('update:modelValue', v)
})

const fields = computed(() => {
  const f = props.formular
  if (!f) return []
  const toItem = x => ({ id: x.feld_id, name: x.feld_name, type: x.type })
  return [
    ...(f.textfelder  ?? []).map(toItem),
    ...(f.zahlfelder  ?? []).map(toItem),
    ...(f.datumfelder ?? []).map(toItem),
    ...(f.boolfelder  ?? []).map(toItem)
  ]
})

function buildValueMaps (filled) {
  const byId = new Map()
  const byName = {}
  if (filled) {
    const push = arr => (arr || []).forEach(x => {
      if (x && x.feld_id !== undefined) {
        byId.set(String(x.feld_id), x.value)
        byName[x.feld_name] = x.value
      }
    })
    push(filled.textfelder)
    push(filled.zahlfelder)
    push(filled.datumfelder)
    push(filled.boolfelder)
    if (filled.values_by_name && typeof filled.values_by_name === 'object') {
      Object.assign(byName, filled.values_by_name)
    }
  }
  return { byId, byName }
}

const form = ref({})
const isGlobal = ref(false)

function coerceForType (type, v) {
  if (type === 'boolean') return Boolean(v)
  if (type === 'int') {
    const n = Number.parseInt(v, 10)
    return Number.isFinite(n) ? n : null
  }
  if (type === 'date') {
    return (v && String(v)) || '' // ISO 'YYYY-MM-DD'
  }
  // string
  return v == null ? '' : String(v)
}

function resetForm () {
  const { byId, byName } = buildValueMaps(props.filled)
  const init = {}
  for (const f of fields.value) {
    const raw = byId.has(String(f.id)) ? byId.get(String(f.id)) : byName[f.name]
    init[f.id] = coerceForType(f.type, raw)
  }
  form.value = init
  isGlobal.value = false
}

watch(() => props.formular, resetForm, { immediate: true, deep: true })
watch(() => props.filled,   resetForm, { immediate: true, deep: true })
watch(() => model.value, (open) => { if (open) resetForm() })

function onCancel () {
  emit('cancel')
  model.value = false
}

function onSave () {
  const valuesById   = {}
  const valuesByName = {}
  for (const f of fields.value) {
    const val = coerceForType(f.type, form.value[f.id])
    valuesById[f.id]     = val
    valuesByName[f.name] = val
  }
  emit('submit', {
    formularId: props.formular?.formular_id ?? null,
    valuesById,
    valuesByName,
    global: isGlobal.value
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
