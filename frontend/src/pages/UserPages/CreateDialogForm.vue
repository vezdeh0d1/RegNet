<template>
  <q-dialog v-model="model" persistent @escape-key="onCancel">
    <q-card style="width: 640px; max-width: 95vw">
      <q-card-section class="row items-center">
        <div class="text-h6">Mein Formular 1</div>
        <q-space />
        <q-btn flat round dense icon="close" @click="onCancel" />
      </q-card-section>

      <q-separator />

      <q-card-section class="q-pt-md">
        <div class="q-mb-md">
          <q-input v-model="formName" label="Name der Vorlage" dense filled />
        </div>

        <div class="row text-caption q-pb-xs text-grey-7">
          <div class="col-12 col-md-10">Feldname</div>
          <div class="col-12 col-md-2 text-center">Aktionen</div>
        </div>

        <div
          v-for="(f, i) in fields"
          :key="f.id"
          class="row items-start q-col-gutter-sm q-mb-sm"
        >
          <div class="col-12 col-md-10">
            <q-input
              v-model="f.label"
              dense
              filled
              placeholder="z. B. Titel"
            />
          </div>

          <div class="col-12 col-md-2 flex items-center justify-around">
            <q-btn round dense flat icon="notifications">
              <q-menu anchor="bottom right" self="top right" auto-close>
                <q-list style="min-width: 180px">
                  <q-item clickable>
                    <q-item-section>Trigger 1 (Platzhalter)</q-item-section>
                  </q-item>
                  <q-item clickable>
                    <q-item-section>Trigger 2 (Platzhalter)</q-item-section>
                  </q-item>
                </q-list>
              </q-menu>
            </q-btn>

            <q-btn round dense flat icon="delete" color="negative" @click="removeField(i)" />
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
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({ modelValue: { type: Boolean, default: false } })
const emit  = defineEmits(['update:modelValue', 'submit', 'cancel'])
const model = ref(props.modelValue)
watch(() => props.modelValue, v => (model.value = v))
watch(model, v => emit('update:modelValue', v))

const formName = ref('Neue Vorlage')
const fields = ref([ makeField() ])

function makeField () {
  return { id: rid(), label: '' }
}
function addField () {
  fields.value.push(makeField())
}
function removeField (idx) {
  if (fields.value.length > 1) fields.value.splice(idx, 1)
}

function slugify (s) {
  return s.toString().trim().toLowerCase()
    .replace(/\s+/g, '_')
    .replace(/[^a-z0-9_]/g, '')
    .replace(/^(\d)/, '_$1')
}
function uniqueKeysFromLabels (labels) {
  const used = new Set()
  const keys = []
  for (const raw of labels) {
    let base = slugify(raw || 'feld')
    if (!base) base = 'feld'
    let key = base
    let n = 2
    while (used.has(key)) {
      key = `${base}_${n++}`
    }
    used.add(key)
    keys.push(key)
  }
  return keys
}

function onCancel () {
  emit('cancel')
  model.value = false
}
function onCreate () {
  const labels = fields.value.map(f => f.label || '')
  const keys = uniqueKeysFromLabels(labels)
  const fieldDefs = labels.map((label, i) => ({ key: keys[i], label: label || `Feld ${i+1}` }))
  const initialValues = Object.fromEntries(keys.map(k => [k, '']))

  const payload = {
    name: formName.value || 'Neue Vorlage',
    fields: fieldDefs,
    initialValues
  }

  console.log('FORM TEMPLATE JSON:\n', JSON.stringify(payload, null, 2))
  emit('submit', payload)
  model.value = false
}

function rid () {
  try {
    return [...crypto.getRandomValues(new Uint8Array(8))]
      .map(b => b.toString(16).padStart(2, '0')).join('')
  } catch {
    return Math.random().toString(36).slice(2, 10)
  }
}
</script>
