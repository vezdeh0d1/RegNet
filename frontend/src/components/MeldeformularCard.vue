<template>
  <q-card
    flat
    bordered
    class="my-card"
    :class="$q.dark.isActive ? 'bg-grey-9' : 'bg-grey-2'"
    :style="cardStyle"
  >
    <q-card-section>
      <div class="row items-center no-wrap">
        <div class="col">
          <div class="text-h6">{{ title }}</div>
          <div v-if="subtitle" class="text-subtitle2">{{ subtitle }}</div>
        </div>

        <div class="col-auto" v-if="showMenu">
          <q-btn color="grey-7" round flat icon="more_vert">
            <q-menu cover auto-close>
              <q-list>
                <!-- <q-item clickable v-close-popup @click="$emit('remove')">
+                  <q-item-section>{{ removeLabel }}</q-item-section>
+                </q-item> -->
                <q-item clickable v-close-popup @click="onExportClick">
                  <q-item-section>{{ exportLabel }}</q-item-section>
                </q-item>
              </q-list>
            </q-menu>
          </q-btn>
        </div>
      </div>
    </q-card-section>

    <q-card-section>
      <slot>
        {{ text }}
      </slot>
    </q-card-section>

    <!--
    <q-separator />

    <q-card-actions align="left" class="q-gutter-sm q-pa-md" v-if="showBadges">
      <slot name="badges">
        <q-badge
          v-for="(b, i) in badges"
          :key="i"
          v-bind="mergeBadgeProps(b)"
        />
      </slot>
    </q-card-actions>
    -->
  </q-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: 'Formular 1' },
  subtitle: { type: String, default: 'test' },
  text: {
    type: String,
    default:
      'Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.'
  },
  maxWidth: { type: [Number, String], default: 250 },

  showMenu: { type: Boolean, default: true },
  removeLabel: { type: String, default: 'Meldeformular löschen' },
  exportLabel: { type: String, default: 'Meldeformular exportieren' },

  showBadges: { type: Boolean, default: true },

  badges: {
    type: Array,
    default: () => ([
      { outline: true, color: 'primary', label: 'Outline' },
      { outline: true, color: 'orange',  label: 'Outline' },
      { outline: true, color: 'secondary', label: 'Outline' }
    ])
  },

  badgeDefaults: {
    type: Object,
    default: () => ({})
  },

  exportData: { type: [Array, Object], default: null },
  exportFileName: { type: String, default: '' }
})

const emit = defineEmits(['remove', 'export'])

const cardStyle = computed(() => {
  const mw = typeof props.maxWidth === 'number' ? `${props.maxWidth}px` : props.maxWidth
  return { width: '100%', maxWidth: mw }
})

function onExportClick () {
  if (props.exportData) {
    const xml = toXoevXml(props.exportData)
    const name = slugify(
      props.exportFileName ||
      getName(props.exportData) ||
      props.title ||
      'formular'
    )
    downloadXml(`${name}.xml`, xml)
  } else {
    emit('export')
  }
}

function getName (form) {
  if (!form) return ''
  return form.formular_name || form.name || form.title || ''
}

function mapType (raw) {
  const t = String(raw || '').toLowerCase()
  if (['text','string'].includes(t)) return 'string'
  if (['zahl','int','integer','number'].includes(t)) return 'int'
  if (['bool','boolean','checkbox'].includes(t)) return 'boolean'
  if (['date','datum','datetime'].includes(t)) return 'date'
  return 'string'
}

function normalizeFields (input) {
  const out = []
  if (Array.isArray(input?.fields) && input.fields.length) {
    out.push(...input.fields)
  } else if (Array.isArray(input)) {
    out.push(...input)
  } else {
    if (Array.isArray(input?.felder)) out.push(...input.felder)
    if (Array.isArray(input?.textfelder)) out.push(...input.textfelder.map(x => ({ ...x, type: 'string' })))
    if (Array.isArray(input?.zahlfelder)) out.push(...input.zahlfelder.map(x => ({ ...x, type: 'int' })))
    if (Array.isArray(input?.datumfelder)) out.push(...input.datumfelder.map(x => ({ ...x, type: 'date' })))
    if (Array.isArray(input?.boolfelder)) out.push(...input.boolfelder.map(x => ({ ...x, type: 'boolean' })))
    if (Array.isArray(input?.schema?.fields)) out.push(...input.schema.fields)
    if (Array.isArray(input?.definition?.fields)) out.push(...input.definition.fields)
  }

  return out.map(f => ({
    feld_name: (f?.feld_name || f?.bezeichnung || f?.name || '').trim(),
    type: mapType(f?.type || f?.datentyp || f?.datatype || f?.typ),
    trigger: (() => {
      const tr = f?.trigger
      if (!tr) return null
      const notify = String(tr.notify ?? tr.benachrichtigungAb ?? '').trim()
      const autoReject = String(tr.autoReject ?? tr.automatischeAblehnungAb ?? '').trim()
      const enabled = !!(tr.enabled ?? (notify || autoReject))
      if (!notify && !autoReject) return null
      return { enabled, notify, autoReject }
    })()
  })).filter(f => f.feld_name)
}

function xmlEscape (s = '') {
  return String(s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;')
}

function toXoevXml (form) {
  const XOEVD_NS = 'http://xoev.de/schemas/formular/1.0'
  const name = getName(form) || 'Importierte Vorlage'
  const fields = normalizeFields(form)

  const lines = []
  lines.push(`<?xml version="1.0" encoding="UTF-8"?>`)
  lines.push(
    `<xoev:formular xmlns:xoev="${XOEVD_NS}" version="1.0" name="${xmlEscape(name)}">`
  )

  for (const f of fields) {
    const label = xmlEscape(f.feld_name || '')
    const type = mapType(f.type)
    lines.push(`  <xoev:feld>`)
    lines.push(`    <xoev:bezeichnung>${label}</xoev:bezeichnung>`)
    lines.push(`    <xoev:datentyp>${type}</xoev:datentyp>`)

    const trigDisabled = type === 'date' || type === 'boolean'
    const tr = f?.trigger || null
    const notify = String(tr?.notify || '').trim()
    const autoReject = String(tr?.autoReject || '').trim()
    const enabled = !!tr?.enabled && (!!notify || !!autoReject)

    if (!trigDisabled && enabled) {
      lines.push(`    <xoev:trigger>`)
      if (notify) lines.push(`      <xoev:benachrichtigungAb>${xmlEscape(notify)}</xoev:benachrichtigungAb>`)
      if (autoReject) lines.push(`      <xoev:automatischeAblehnungAb>${xmlEscape(autoReject)}</xoev:automatischeAblehnungAb>`)
      lines.push(`    </xoev:trigger>`)
    }

    lines.push(`  </xoev:feld>`)
  }

  lines.push(`</xoev:formular>`)
  return lines.join('\n')
}

function downloadXml (filename, xmlText) {
  const blob = new Blob([xmlText], { type: 'application/xml;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  a.remove()
  URL.revokeObjectURL(url)
}

function slugify (s) {
  return String(s || '')
    .toLowerCase()
    .normalize('NFKD').replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/(^-|-$)+/g, '') || 'formular'
}
</script>

<style lang="sass" scoped>
.my-card
  width: 100%
</style>
