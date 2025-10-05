<template>
  <div class="q-pa-xl flex flex-center bg-soft">
    <div class="uploader-wrap">
      <q-uploader
        style="width: 100%"
        class="pretty-uploader"
        color="primary"
        flat
        bordered
        square
        label="Bitte eine XML-Datei auswählen oder einfach hierher ziehen."
        :auto-upload="false"
        :max-files="1"
        :no-thumbnails="true"
        accept=".xml,application/xml,text/xml"
        @added="onAdded"
        @rejected="onRejected"
      />

      <div class="q-mt-md flex justify-end">
        <q-btn flat label="Schließen" @click="$emit('close')" />
      </div>
    </div>
  </div>
</template>

<script>
import { useQuasar } from 'quasar'

export default {
  name: 'XmlUploader',
  emits: ['imported','close'],
  setup (_props, { emit }) {
    const $q = useQuasar()

    function onRejected (rejectedEntries) {
      $q.notify({
        type: 'negative',
        message: `${rejectedEntries.length} Datei(en) entsprechen nicht den Upload-Bedingungen (nur XML).`
      })
    }

    async function onAdded (files) {
      const f = files?.[0]
      const file = f?.__nativeFile || f
      if (!file) return

      try {
        const text = await readAsText(file)
        const data = parseXoevXml(text)
        if (!data.fields?.length) {
          throw new Error('In der XML wurden keine Felder gefunden.')
        }
        emit('imported', data)
        $q.notify({ type: 'positive', message: 'XML erfolgreich importiert.' })
      } catch (e) {
        console.error(e)
        $q.notify({ type: 'negative', message: e?.message || 'Fehler beim Import.' })
      }
    }

    function readAsText (file) {
      return new Promise((resolve, reject) => {
        const r = new FileReader()
        r.onload = () => resolve(r.result)
        r.onerror = reject
        r.readAsText(file, 'utf-8')
      })
    }

    function getFirstByLocalName (root, names) {
      const set = Array.isArray(names) ? names : [names]
      const stack = [root]
      while (stack.length) {
        const n = stack.shift()
        if (n?.nodeType === 1 && set.includes(n.localName)) return n
        if (n?.children?.length) stack.push(...n.children)
      }
      return null
    }
    function getAllByLocalName (root, name) {
      const out = []
      const stack = [root]
      while (stack.length) {
        const n = stack.shift()
        if (n?.nodeType === 1 && n.localName === name) out.push(n)
        if (n?.children?.length) stack.push(...n.children)
      }
      return out
    }
    function textOf (el) {
      return (el?.textContent || '').trim()
    }

    function parseXoevXml (xmlString) {
      const parser = new DOMParser()
      const doc = parser.parseFromString(xmlString, 'application/xml')
      const parserErr = doc.querySelector('parsererror')
      if (parserErr) throw new Error('XML ist ungültig.')

      const root = getFirstByLocalName(doc, ['formular','template','form'])
      if (!root) throw new Error('Wurzelelement <formular> wurde nicht gefunden.')

      const nameAttr = root.getAttribute('name') || root.getAttribute('titel') || ''
      const nameNode = getFirstByLocalName(root, ['bezeichnung','name','titel'])
      const name = (nameAttr || textOf(nameNode) || 'Importierte Vorlage').trim()

      const feldNodes = getAllByLocalName(root, 'feld')
      const itemNodes = feldNodes.length ? feldNodes : getAllByLocalName(root, 'item')
      const fields = itemNodes.map(node => {
        const bez = getFirstByLocalName(node, ['bezeichnung','name','label'])
        const typ = getFirstByLocalName(node, ['datentyp','typ','type'])
        const trig = getFirstByLocalName(node, ['trigger'])

        const trigger = trig ? {
          notify: textOf(getFirstByLocalName(trig, ['benachrichtigungAb','notify'])) || (trig.getAttribute('benachrichtigungAb') || trig.getAttribute('notify') || ''),
          autoReject: textOf(getFirstByLocalName(trig, ['automatischeAblehnungAb','autoReject'])) || (trig.getAttribute('automatischeAblehnungAb') || trig.getAttribute('autoReject') || '')
        } : null

        return {
          name: (node.getAttribute('name') || node.getAttribute('bezeichnung') || textOf(bez) || '').trim(),
          type: (node.getAttribute('datentyp') || node.getAttribute('typ') || textOf(typ) || 'string').trim(),
          trigger
        }
      }).filter(f => f.name)

      return { name, fields }
    }

    return { onRejected, onAdded }
  }
}
</script>

<style scoped>
.bg-soft {
  background: linear-gradient(180deg, #fafafa, #f5f5f5);
}

.uploader-wrap {
  width: 100%;
  max-width: 640px;
}

.pretty-uploader {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 6px 24px rgba(0,0,0,0.06);
}

.pretty-uploader :deep(.q-uploader__list) {
  min-height: 200px;
  border: 2px dashed rgba(0,0,0,0.12);
  border-radius: 12px;
}

.pretty-uploader :deep(.q-uploader__file) {
  border-radius: 10px;
}

.pretty-uploader :deep(.q-uploader__header) {
  background: #fff;
  border-bottom: 1px solid rgba(0,0,0,0.06);
}
</style>
