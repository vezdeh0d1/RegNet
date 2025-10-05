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
      <MeldeformularCard
        v-for="(f, i) in filteredFormulare"
        :key="keyFor(f, i)"
        :title="f.name"
        :subtitle="subtitleFor(f)"
        :text="feldPreview(f)"
        :maxWidth="360"
        :badges="placeholderBadges"

        :exportData="f.exportPayload"
        :exportFileName="f.name"

        @remove="onRemoveClick(f)"
      />

      <q-card-section class="add-card flex column items-center justify-center">
        <q-btn
          round
					dense
          size="24px"
          color="primary"
          icon="add"
          aria-label="Add new form"
          @click="openCreate"
        />
        <div class="text-caption q-mt-sm">Meldeformular erstellen</div>
      </q-card-section>
    </div>

    <CreateDialogForm
      v-model="createOpen"
      @submit="handleCreateSubmit"
      @cancel="handleCreateCancel"
    />
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useQuasar, LocalStorage } from 'quasar'
import MeldeformularCard from 'src/components/MeldeformularCard.vue'
import CreateDialogForm from './CreateDialogForm.vue'

defineOptions({ name: 'AdminTab1' })

const $q = useQuasar()
const API_BASE = '/api/formulare'

const createOpen = ref(false)
const search = ref('')

const formulare = ref([])
const serverIds = ref(new Set())

const norm = s =>
  (s ?? '').toString().toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '')

function toId (f) {
  const raw = pick(f, ['formularId', 'formular_id', 'formularID', 'FORMULARID', 'id', 'ID'])
  const n = Number(raw)
  return Number.isFinite(n) ? n : NaN
}

function namesFromAny (obj) {
  if (obj?.formularfeld?.alleNamen) return obj.formularfeld.alleNamen
  const p = obj
  const pick = x => (x || []).map(y => (y?.feld_name || '').trim()).filter(Boolean)
  return [...pick(p?.textfelder), ...pick(p?.zahlfelder), ...pick(p?.datumfelder), ...pick(p?.boolfelder)]
}

function pick (obj, keys = []) {
  for (const k of keys) {
    if (obj && Object.prototype.hasOwnProperty.call(obj, k) && obj[k] != null) return obj[k]
  }
  return undefined
}



function cleanTrigger (tr) {
  if (!tr) return null
  const notify = String(tr.auto_notify ?? tr.notify ?? tr.benachrichtigungAb ?? '').trim()
  const autoReject = String(tr.autoReject ?? tr.automatischeAblehnungAb ?? '').trim()
  const enabled = !!(tr.enabled ?? (notify || autoReject))
  if (!notify && !autoReject) return null
  return { enabled, notify, autoReject }
}
function mapType (t) {
  const s = String(t || '').toLowerCase()
  if (['text','string'].includes(s)) return 'string'
  if (['zahl','int','integer','number'].includes(s)) return 'int'
  if (['bool','boolean','checkbox'].includes(s)) return 'boolean'
  if (['date','datum','datetime'].includes(s)) return 'date'
  return 'string'
}
function pushGroup (target, arr, type) {
  if (!Array.isArray(arr)) return
  for (const x of arr) {
    const name = (x?.feld_name || x?.bezeichnung || x?.name || '').trim()
    if (!name) continue
    target.push({
      feld_name: name,
      type,
      trigger: cleanTrigger(x?.trigger)
    })
  }
}
function buildExportPayload (obj) {
  const name =
    obj?.formular_name ?? obj?.name ?? obj?.title ?? 'Unbenannt'

  if (Array.isArray(obj?.fields) && obj.fields.length) {
    const fields = obj.fields
      .map(x => ({
        feld_name: (x?.feld_name || x?.bezeichnung || x?.name || '').trim(),
        type: mapType(x?.type || x?.datentyp),
        trigger: cleanTrigger(x?.trigger)
      }))
      .filter(x => x.feld_name)
    return { name, fields }
  }

  const fields = []
  pushGroup(fields, obj?.textfelder, 'string')
  pushGroup(fields, obj?.zahlfelder, 'int')
  pushGroup(fields, obj?.datumfelder, 'date')
  pushGroup(fields, obj?.boolfelder, 'boolean')

  if (Array.isArray(obj?.felder)) {
    for (const x of obj.felder) {
      const n = (x?.feld_name || x?.bezeichnung || x?.name || '').trim()
      if (!n) continue
      fields.push({
        feld_name: n,
        type: mapType(x?.type || x?.datentyp),
        trigger: cleanTrigger(x?.trigger)
      })
    }
  }

  if (!fields.length && Array.isArray(obj?.formularfeld?.alleNamen)) {
    for (const n of obj.formularfeld.alleNamen) {
      const name2 = String(n || '').trim()
      if (!name2) continue
      fields.push({ feld_name: name2, type: 'string', trigger: null })
    }
  }

  return { name, fields }
}

function normalizeItem (it, clientOnly = false) {
  const id = toId(it)
  return {
    formularId: Number.isFinite(id) ? id : undefined,
    name: pick(it, ['name', 'formular_name', 'NAME']) ?? 'Unbenannt',
    formularfeld: it.formularfeld ?? { alleNamen: namesFromAny(it) ?? [] },
    exportPayload: buildExportPayload(it),
    _clientOnly: !!clientOnly
  }
}

function setServerIds (list) {
  const s = new Set()
  for (const it of list) {
    const id = toId(it)
    if (Number.isFinite(id) && id > 0) s.add(id)
  }
  serverIds.value = s
}
const isPersistedId = id => serverIds.value.has(id)

function uniqueServerList (arr) {
  return Array.isArray(arr) ? arr.slice() : []
}

function syncWithServer (serverArr) {
  const drafts = formulare.value.filter(x => toId(x) < 0)
  const serverUnique = uniqueServerList(serverArr).map(x => normalizeItem(x, false))
  setServerIds(serverUnique)
  formulare.value = [...serverUnique, ...drafts]
}

const filteredFormulare = computed(() => {
  const q = norm(search.value)
  if (!q) return formulare.value
  return formulare.value.filter(f => norm(f?.name).includes(q))
})

function subtitleFor (f) {
  const id = toId(f)
  return (f._clientOnly || id < 0) ? `ID: Entwurf (${id})` : `ID: ${id}`
}

function feldPreview (f) {
  const fields = f?.formularfeld?.alleNamen || []
  if (!fields.length) return ' '
  const first = fields.slice(0, 3).join(', ')
  return fields.length > 3 ? `${first} …` : first
}

const placeholderBadges = [
  { label: 'Tag 1', color: 'orange', outline: true, rounded: true },
  { label: 'Tag 2', color: 'secondary', outline: true, rounded: true },
  { label: 'Tag 3', color: 'primary', outline: true, rounded: true }
]

function openCreate () { createOpen.value = true }

async function loadFormulare () {
  const auth = LocalStorage.getItem('basicAuth') || localStorage.getItem('basicAuth') || ''
  const res = await fetch(`${API_BASE}/all`, {
    method: 'GET',
    headers: { ...(auth ? { 'Authorization': auth } : {}), 'Accept': 'application/json' }
  })
  const txt = await res.text().catch(() => '')
  if (!res.ok) {
    console.error('GET /api/formulare failed:', res.status, res.statusText, txt)
    throw new Error(`HTTP ${res.status} ${res.statusText} ${txt}`)
  }

  let data
  try {
    data = JSON.parse(txt)
  } catch (e) {
    console.error('Cannot parse JSON from backend:', txt)
    throw e
  }

  dbgGroup('API GET /api/formulare (RAW)', () => {
    console.log('typeof:', Array.isArray(data) ? 'Array' : typeof data)
    console.log('raw value:', data)
    if (Array.isArray(data)) console.table(data)
  })

  const serverListRaw = Array.isArray(data) ? data : [data]

  syncWithServer(serverListRaw)

  dbgGroup('SYNC RESULT', () => {
    console.log('serverIds (unique, >0):', Array.from(serverIds.value))
    console.log('final formulare (objects):', formulare.value)
    console.table(
      formulare.value.map(x => ({
        id: Number(x.formularId),
        name: x.name,
        draft: !!x._clientOnly,
        fields: (x.formularfeld?.alleNamen || []).join(', ')
      }))
    )
  })
}

async function handleCreateSubmit ({ payloadObj, orderedFields }) {
  const uniqueTempId = () => -Date.now() - Math.floor(Math.random() * 1000)

  const optimisticSource = {
    formularId: uniqueTempId(),
    name: payloadObj?.formular_name || 'Neue Vorlage',
    formularfeld: { alleNamen: namesFromAny(payloadObj) },
    textfelder:  payloadObj?.textfelder  || [],
    zahlfelder:  payloadObj?.zahlfelder  || [],
    datumfelder: payloadObj?.datumfelder || [],
    boolfelder:  payloadObj?.boolfelder  || [],
    fields: Array.isArray(orderedFields)
      ? orderedFields.map(f => ({
          feld_name: (f?.feld_name || '').trim(),
          type: mapType(f?.type),
          trigger: cleanTrigger(f?.trigger)
        }))
      : undefined
  }

  const optimistic = normalizeItem(optimisticSource, true)

  formulare.value = [...formulare.value, optimistic]

  try {
    const auth = LocalStorage.getItem('basicAuth') || ''
    const res = await fetch(`${API_BASE}/create`, {
      method: 'POST',
      headers: { ...(auth ? { 'Authorization': auth } : {}), 'Content-Type': 'application/json' },
      body: JSON.stringify(payloadObj)
    })
    const txt = await res.text().catch(() => '')
    if (!res.ok) throw new Error(`HTTP ${res.status} ${res.statusText} ${txt}`)
    await loadFormulare()
		formulare.value = formulare.value.filter(x => !x._clientOnly)
    $q.notify({ type: 'positive', message: 'Vorlage gespeichert' })
  } catch (e) {
    console.error(e)
    $q.notify({ type: 'warning', message: 'Lokal hinzugefügt (Backend noch nicht bereit)' })
  } finally {
    createOpen.value = false
  }
}

function handleCreateCancel () { createOpen.value = false }

function onRemoveClick (f) {
  deleteFormular(f).catch(err => {
    console.error(err)
    $q.notify({ type: 'negative', message: 'Fehler beim Löschen' })
  })
}

async function deleteFormular (f) {
  const id = toId(f)
  if (!Number.isFinite(id)) return

  if (id < 0 || !isPersistedId(id)) {
    formulare.value = formulare.value.filter(x => toId(x) !== id)
    $q.notify({ type: 'positive', message: 'Entfernt' })
    return
  }

  const prev = [...formulare.value]
  formulare.value = formulare.value.filter(x => toId(x) !== id)

  try {
    const auth = LocalStorage.getItem('basicAuth') || localStorage.getItem('basicAuth') || ''
    const res = await fetch(`${API_BASE}/get/${encodeURIComponent(id)}`, {
      method: 'DELETE',
      headers: { ...(auth ? { 'Authorization': auth } : {}), 'Accept': 'application/json' }
    })
    const txt = await res.text().catch(() => '')
    if (!res.ok) throw new Error(`HTTP ${res.status} ${res.statusText} ${txt}`)
    $q.notify({ type: 'positive', message: 'Gelöscht' })
  } catch (e) {
    formulare.value = prev
    throw e
  }
}

function dbgGroup (title, fn) {
  try {
    console.groupCollapsed(title)
    fn && fn()
  } finally {
    console.groupEnd()
  }
}

function keyFor (f, i) {
  const id = toId(f)
  if (Number.isFinite(id)) return id
  const name = (f?.name || 'unnamed').trim()
  return `k:${name}:${i}`
}

onMounted(() => {
  loadFormulare().catch(err => {
    console.error('Failed to load formulare:', err)
    $q.notify({ type: 'negative', message: 'Fehler beim Laden' })
  })
})
</script>

<style scoped>
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}
.add-card {
  min-height: 140px;
  cursor: pointer;
  border: 2px dashed transparent;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.add-card:hover {
  border-color: var(--q-primary);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
</style>
