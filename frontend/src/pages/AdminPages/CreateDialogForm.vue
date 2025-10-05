<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 640px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">Vorlage erstellen</div>
        <q-space />
        <q-btn
          flat
          round
          dense
          icon="file_download"
          aria-label="Importieren"
          class="q-mr-xs"
          @click="onImport"
        >
          <q-tooltip>Importieren</q-tooltip>
        </q-btn>
        <q-btn flat round dense icon="close" aria-label="Schließen" @click="onCancel" />
      </q-card-section>

      <q-separator />

      <q-card-section class="q-pt-md">
        <div class="q-mb-md">
          <q-input v-model="formName" label="Name der Vorlage" dense filled />
        </div>

        <div class="row text-caption q-pb-xs text-grey-7">
          <div class="col-12 col-md-3">Datentyp</div>
          <div class="col-12 col-md-7">Feldname</div>
          <div class="col-12 col-md-2 text-center">Aktionen</div>
        </div>

        <div
          v-for="(f, i) in fields"
          :key="f.feld_id"
          class="row items-start q-col-gutter-sm q-mb-sm"
        >
          <div class="col-12 col-md-3">
            <q-select
              v-model="f.type"
              :options="typeOptions"
              option-label="label"
              option-value="value"
              emit-value
              map-options
              dense
              filled
              popup-content-class="text-body2"
            />
          </div>

          <div class="col-12 col-md-7">
            <q-input
              v-model="f.feld_name"
              dense
              filled
              placeholder="bitte eintippen"
              :label="f.type === 'date' ? 'Feldname (für Datum)' : 'Feldname'"
            />
          </div>

          <div class="col-12 col-md-2 flex items-center justify-around">
            <q-btn
              round dense flat
              :icon="f.trigger?.enabled && !isTriggerDisabled(f) ? 'notifications_active' : 'notifications'"
              :color="f.trigger?.enabled && !isTriggerDisabled(f) ? 'primary' : undefined"
              :disable="isTriggerDisabled(f)"
              @click.stop="!isTriggerDisabled(f) && toggleMenu(f.feld_id)"
            >
              <q-tooltip v-if="isTriggerDisabled(f)">
                Trigger für Datum/Boolean ist deaktiviert
              </q-tooltip>
            </q-btn>

            <q-menu
              no-parent-event
              :model-value="menuOpenId === f.feld_id"
              @update:model-value="val => { if (!val && menuOpenId === f.feld_id) menuOpenId = null }"
              :auto-close="false"
              anchor="bottom right"
              self="top right"
            >
              <q-card style="min-width: 360px; overflow-x: hidden">
                <q-card-section class="q-gutter-sm" style="overflow-x: hidden">
                  <q-input
                    v-model="f.trigger.notify"
                    dense
                    filled
                    label="Benachrichtigung ab"
                    @update:model-value="onTriggerEdit(f)"
                  />
                  <q-input
                    v-model="f.trigger.autoReject"
                    dense
                    filled
                    label="Automatische Ablehnung ab"
                    @update:model-value="onTriggerEdit(f)"
                  />
                  <div class="row items-center justify-between q-mt-sm">
                    <q-btn flat dense icon="close" label="Ausschalten" @click="disableTrigger(f)" v-close-popup />
                    <q-btn
                      color="primary"
                      flat
                      dense
                      icon="check"
                      label="TRIGGER SETZEN"
                      :disable="!hasTriggerValues(f)"
                      @click="() => { enableTrigger(f); menuOpenId = null }"
                      v-close-popup
                    />
                  </div>
                </q-card-section>
              </q-card>
            </q-menu>

            <q-btn
              round dense flat
              icon="delete"
              color="negative"
              @click="removeField(i)"
            />
          </div>
        </div>

        <div class="q-mt-sm">
          <q-btn outline icon="add" label="Feld hinzufügen" @click="addField" />
        </div>
      </q-card-section>

      <q-separator />

        <q-card-actions align="right">
          <q-btn flat label="ABBRECHEN" @click="onCancel" />
          <q-btn color="primary" label="ERSTELLEN" @click="onCreate" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <q-dialog v-model="uploaderOpen">
      <q-card style="width: 640px; max-width: 95vw">
        <Uploader @imported="applyImported" @close="uploaderOpen = false" />
      </q-card>
    </q-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import Uploader from './Uploader.vue'

const props = defineProps({ modelValue: { type: Boolean, default: false } })
const emit  = defineEmits(['update:modelValue', 'submit', 'cancel'])

const uploaderOpen = ref(false)

const model = ref(props.modelValue)
watch(() => props.modelValue, v => (model.value = v))
watch(model, (v, old) => {
  emit('update:modelValue', v)
  if (old === true && v === false) resetForm()
})

const formName = ref('Neue Vorlage')
const formId = ref(ridNumeric())

const typeOptions = [
  { label: 'Text', value: 'string' },
  { label: 'Zahl', value: 'int' },
  { label: 'Checkbox', value: 'boolean' },
  { label: 'Datum', value: 'date' }
]

const fields = ref([ makeField() ])
const menuOpenId = ref(null)

function makeField (over = {}) {
  return {
    feld_id: ridNumeric(),
    feld_name: '',
    type: 'string',
    trigger: { enabled: false, notify: '', autoReject: '' },
    ...over
  }
}
function addField () { fields.value.push(makeField()) }
function removeField (idx) { if (fields.value.length > 1) fields.value.splice(idx, 1) }
function toggleMenu(id) { menuOpenId.value = (menuOpenId.value === id) ? null : id }

function isTriggerDisabled (f) {
  return f.type === 'date' || f.type === 'boolean'
}
function trimOrEmpty(v) { return (typeof v === 'string' ? v.trim() : '') }
function hasTriggerValues(f) { return !!(trimOrEmpty(f.trigger?.notify) || trimOrEmpty(f.trigger?.autoReject)) }
function onTriggerEdit(f) { if (!hasTriggerValues(f)) f.trigger.enabled = false }
function enableTrigger (f) {
  if (isTriggerDisabled(f)) return
  if (!f.trigger) f.trigger = { enabled: false, notify: '', autoReject: '' }
  if (!hasTriggerValues(f)) return
  f.trigger.enabled = true
}
function disableTrigger (f) {
  if (!f.trigger) return
  f.trigger.enabled = false
  f.trigger.notify = ''
  f.trigger.autoReject = ''
}

function onImport () { uploaderOpen.value = true }

function onCancel () {
  emit('cancel')
  model.value = false
}

function onCreate () {
  const toIntOrNull = (v) => {
    const n = parseInt(String(v ?? '').trim(), 10)
    return Number.isFinite(n) ? n : null
  }

  const items = fields.value.map((f) => {
    const feld_name = trimOrEmpty(f.feld_name)
    const disabled = isTriggerDisabled(f)
    return {
      feld_name,
      type: f.type,
      trigger: {
        enabled: disabled ? false : !!f.trigger?.enabled,
        auto_notify: disabled ? null : toIntOrNull(f.trigger?.notify),
        autoReject:  disabled ? null : toIntOrNull(f.trigger?.autoReject)
      }
    }
  })

  const key = (formName.value && formName.value.trim()) ? formName.value.trim() : 'Neue Vorlage'

  const textfelder  = items.filter(x => x.type === 'string').map(({ feld_name, type, trigger }) => ({ feld_name, type, trigger }))
  const zahlfelder  = items.filter(x => x.type === 'int'    ).map(({ feld_name, type, trigger }) => ({ feld_name, type, trigger }))
  const datumfelder = items.filter(x => x.type === 'date'   ).map(({ feld_name, type, trigger }) => ({ feld_name, type, trigger }))
  const boolfelder  = items.filter(x => x.type === 'boolean').map(({ feld_name, type, trigger }) => ({ feld_name, type, trigger }))

  const payloadObj = {
    formular_name: key,
    textfelder,
    zahlfelder,
    datumfelder,
    boolfelder
  }

  const prettyJson   = JSON.stringify(payloadObj, null, 2)
  const tripleQuoted = `"""${JSON.stringify(payloadObj)}"""`

  console.log('[CreateDialogForm] POST payload:', payloadObj)
  emit('submit', { tripleQuoted, prettyJson, payloadObj, orderedFields: items })
  model.value = false
}

function applyImported (data) {
  if (data?.name) formName.value = data.name

  if (Array.isArray(data?.fields) && data.fields.length) {
    fields.value = data.fields.map(f => makeField({
      feld_name: trimOrEmpty(f.name),
      type: normalizeType(f.type),
      trigger: normalizeTrigger(f.trigger, f.type)
    }))
  }

  uploaderOpen.value = false
}

function normalizeType (raw) {
  const t = String(raw || '').toLowerCase()
  if (['text','string'].includes(t)) return 'string'
  if (['zahl','int','integer','number'].includes(t)) return 'int'
  if (['bool','boolean','checkbox'].includes(t)) return 'boolean'
  if (['date','datum','datetime'].includes(t)) return 'date'
  return 'string'
}
function normalizeTrigger (tr, type) {
  const disabled = ['date', 'boolean'].includes(normalizeType(type))
  const base = { enabled: false, notify: '', autoReject: '' }
  if (!tr || disabled) return base
  const notify = trimOrEmpty(tr.notify)
  const autoReject = trimOrEmpty(tr.autoReject)
  return {
    enabled: !!(notify || autoReject),
    notify,
    autoReject
  }
}

function resetForm () {
  formName.value = 'Neue Vorlage'
  formId.value = ridNumeric()
  fields.value = [ makeField() ]
  menuOpenId.value = null
  uploaderOpen.value = false
}

function ridNumeric (len = 7) {
  try {
    const buf = new Uint8Array(len)
    crypto.getRandomValues(buf)
    return Array.from(buf, b => (b % 10).toString()).join('')
  } catch {
    let s = ''
    while (s.length < len) s += Math.floor(Math.random() * 10).toString()
    return s
  }
}
</script>
