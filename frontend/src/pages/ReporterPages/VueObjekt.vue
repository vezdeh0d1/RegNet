<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 720px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">
          {{ formSchema?.formular_name || 'Mein Formular' }}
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
        <div v-if="loading" class="text-grey">Laden…</div>

        <div
          v-else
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
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { LocalStorage } from 'quasar'

defineOptions({ name: 'ShowObjektReadonly' })

/* ==== PROPS ==== */
const props = defineProps({
  modelValue: { type: Boolean, default: false },
  objectId:   { type: [String, Number], default: null }, 
  formular:   { type: Object,  default: null  },         
  filled:     { type: Object,  default: null  },
})

const emit = defineEmits(['update:modelValue', 'approve', 'reject', 'cancel'])

/* ==== v-model ==== */
const model = computed({
  get: () => props.modelValue,
  set: v  => emit('update:modelValue', v)
})

const loading   = ref(false)
const verMenu   = ref(false)
const versions  = ['Version 1', 'Version 2', 'Version 3']

const formSchema = ref(null) 
const formData   = ref(null) 

const API_DETAIL = id => `/api/object/${encodeURIComponent(id)}`

function getCI (obj, key) {
  if (!obj || typeof obj !== 'object') return undefined
  const k = String(key).toLowerCase()
  for (const r of Object.keys(obj)) if (r.toLowerCase() === k) return obj[r]
  return undefined
}
function getPathCI (obj, path) {
  const segs = String(path).split('.')
  let cur = obj
  for (const seg of segs) {
    cur = getCI(cur, seg)
    if (cur === undefined) return undefined
  }
  return cur
}
function firstPathCI (obj, paths) {
  for (const p of paths) {
    const v = getPathCI(obj, p)
    if (v !== undefined) return v
  }
  return undefined
}
function parseJSONSafe (x) { try { return JSON.parse(x) } catch { return null } }
function decodeRoot (txt) {
  let root = parseJSONSafe(txt) ?? txt
  if (typeof root === 'string') root = parseJSONSafe(root) ?? root
  if (Array.isArray(root) && root.every(x => typeof x === 'string' && x.length <= 1)) {
    const joined = root.join('')
    root = parseJSONSafe(joined) ?? root
  }
  if (Array.isArray(root) && root.every(x => typeof x === 'string')) {
    const mapped = root.map(s => parseJSONSafe(s) ?? s)
    if (mapped.every(v => v && typeof v === 'object')) root = mapped
  }
  return root
}
function parseElementToContent (elem) {
  if (!elem) return null
  if (typeof elem === 'string') {
    const asObj = parseJSONSafe(elem)
    if (asObj && typeof asObj === 'object') elem = asObj
  }
  const rawInhalt = firstPathCI(elem, [
    'INHALT','inhalt','content','payload',
    'attributes.inhalt','attributes.content',
    'objekt.inhalt','object.inhalt','data.inhalt'
  ])
  if (typeof rawInhalt === 'string') return parseJSONSafe(rawInhalt)
  if (rawInhalt && typeof rawInhalt === 'object') return rawInhalt
  if (elem && typeof elem === 'object' && elem.textfelder) return elem
  return null
}

/* ==== mapping ==== */
const fields = computed(() => {
  const f = formSchema.value
  if (!f) return []
  const toItem = x => ({ id: x.feld_id, name: x.feld_name, type: x.type })
  return [
    ...(f.textfelder  ?? []).map(toItem),
    ...(f.zahlfelder  ?? []).map(toItem),
    ...(f.datumfelder ?? []).map(toItem),
    ...(f.boolfelder  ?? []).map(toItem)
  ]
})

function buildValueMaps (filledObj) {
  const byId = new Map()
  const byName = {}
  if (filledObj) {
    const push = arr => (arr || []).forEach(x => {
      if (x && x.feld_id !== undefined) {
        byId.set(String(x.feld_id), x.value)
        byName[x.feld_name] = x.value
      }
    })
    push(filledObj.textfelder)
    push(filledObj.zahlfelder)
    push(filledObj.datumfelder)
    push(filledObj.boolfelder)
    if (filledObj.values_by_name && typeof filledObj.values_by_name === 'object') {
      Object.assign(byName, filledObj.values_by_name)
    }
  }
  return { byId, byName }
}

const form     = ref({})

function coerceForType (type, v) {
  if (type === 'boolean') return Boolean(v)
  if (type === 'int') {
    const n = Number.parseInt(v, 10)
    return Number.isFinite(n) ? n : null
  }
  if (type === 'date') return (v && String(v)) || ''
  return v == null ? '' : String(v)
}
function displayBoolean (v) { return v ? 'Ja' : 'Nein' }
function displayValue (type, v) {
  if (type === 'date') return v || '—'
  if (type === 'int')  return (v ?? '') === '' ? '—' : String(v)
  return (v ?? '') === '' ? '—' : String(v)
}

function resetForm () {
  const { byId, byName } = buildValueMaps(formData.value)
  const init = {}
  for (const f of fields.value) {
    const raw = byId.has(String(f.id)) ? byId.get(String(f.id)) : byName[f.name]
    init[f.id] = coerceForType(f.type, raw)
  }
  form.value = init
}

async function loadDetailIfNeeded () {
  // 1) Wir verwenden die übergebenen Requisiten, falls vorhanden
  if (props.formular || props.filled) {
    formSchema.value = props.formular || props.filled || null
    formData.value   = props.filled   || props.formular || null
    resetForm()
    return
  }

  // 2) Andernfalls nehmen wir objectId
  const id = props.objectId
  if (id == null || id === '') {
    formSchema.value = null
    formData.value   = null
    resetForm()
    return
  }

  loading.value = true
  try {
    const auth = LocalStorage.getItem('basicAuth') || localStorage.getItem('basicAuth') || ''
    const res  = await fetch(API_DETAIL(id), {
      method: 'GET',
      headers: { ...(auth ? { 'Authorization': auth } : {}), 'Accept': 'application/json' }
    })
    const txt = await res.text().catch(() => '')
    if (!res.ok) throw new Error(`HTTP ${res.status} ${res.statusText} ${txt}`)

    const root = decodeRoot(txt)
    const node = Array.isArray(root) ? root[0] : root
    const content = parseElementToContent(node)

    formSchema.value = content
    formData.value   = content
  } catch (e) {
    console.error('ShowObjekt: failed to load detail:', e)
    formSchema.value = null
    formData.value   = null
  } finally {
    loading.value = false
    resetForm()
  }
}

/* ==== WATCHERS ==== */
watch(() => props.modelValue, (open) => { if (open) loadDetailIfNeeded() })
watch(() => props.objectId,   () => { if (model.value) loadDetailIfNeeded() })
watch(() => props.formular,   () => { if (model.value) loadDetailIfNeeded() }, { deep: true })
watch(() => props.filled,     () => { if (model.value) loadDetailIfNeeded() }, { deep: true })

/* ==== BUTTONS ==== */
function onCancel () {
  emit('cancel')
  model.value = false
}

/* ==== Versions ==== */
function onPickVersion (v) {
  console.log('Picked:', v)
}
</script>

<style scoped>
.rounded-borders { border-radius: 10px; }
</style>
