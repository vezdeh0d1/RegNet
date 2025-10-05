<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 720px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">
          {{ formular?.formular_name || 'Mein Formular' }}
        </div>
        <q-space />

        <q-btn
          flat
          round
          dense
          icon="history"
          aria-label="Versionen"
          ref="verBtn"
          @click="verMenu = true"
        />
        <q-menu
          v-model="verMenu"
          :anchor="'top right'"
          :self="'bottom right'"
          :fit="true"
          :no-parent-event="true"
          :target="$refs.verBtn?.$el"
        >
          <q-list dense bordered padding>
            <q-item
              v-for="v in versions"
              :key="v"
              clickable
              v-close-popup
              @click="onPickVersion(v)"
            >
              <q-item-section>{{ v }}</q-item-section>
            </q-item>
          </q-list>
        </q-menu>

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

          <div class="q-pa-md bg-grey-2 rounded-borders text-body2 fullwidth-field">
            <span v-if="f.type === 'boolean'">
              {{ displayBoolean(form[f.id]) }}
            </span>
            <span v-else>
              {{ displayValue(f.type, form[f.id]) }}
            </span>
          </div>
        </div>
      </q-card-section>

      <q-separator />

      <q-card-actions align="right" class="q-pb-md">
        <div class="row items-center q-gutter-sm">
          <q-toggle
            v-if="showGlobal"
            v-model="isGlobal"
            color="primary"
            :left-label="true"
            label="Objekt global sichtbar machen"
          />
          <q-btn
            outline
            color="negative"
            icon="close"
            label="Ablehnen"
            @click="onReject"
          />
          <q-btn
            unelevated
            color="positive"
            icon="check"
            label="Freischalten"
            @click="onApprove"
          />
        </div>
      </q-card-actions>
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

defineOptions({ name: 'ShowObjektReadonly' })

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  formular:   { type: Object,  default: null  },
  filled:     { type: Object,  default: null  },
  showGlobal: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'approve', 'reject', 'cancel'])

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
    return (v && String(v)) || ''
  }
  // string
  return v == null ? '' : String(v)
}

function displayBoolean (v) {
  return v ? 'Ja' : 'Nein'
}

function displayValue (type, v) {
  if (type === 'date') {
    return v || '—'
  }
  if (type === 'int') {
    return (v ?? '') === '' ? '—' : String(v)
  }
  return (v ?? '') === '' ? '—' : String(v)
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

function collectPayload () {
  const valuesById = {}
  const valuesByName = {}
  for (const f of fields.value) {
    const val = coerceForType(f.type, form.value[f.id])
    valuesById[f.id]     = val
    valuesByName[f.name] = val
  }
  return {
    formularId: props.formular?.formular_id ?? null,
    valuesById,
    valuesByName,
    global: isGlobal.value
  }
}

function onApprove () {
  emit('approve', collectPayload())
  model.value = false
}

function onReject () {
  emit('reject', collectPayload())
  model.value = false
}

/* ===== Versionsmenü ===== */
const verMenu = ref(false)
const versions = ['Version 1', 'Version 2', 'Version 3']

function onPickVersion (v) {

  console.log('Picked:', v)
}
</script>

<style scoped>
.rounded-borders { border-radius: 10px; }
</style>
