<template>
	<div>Antwort von back: {{ hello }}</div>
	<MeldeformularCard
		title="Titel"
  	subtitle="subtitle"
  	text="texttexttexttexttexttexttexttexttexttext
		texttexttexttexttexttexttexttexttexttext
		texttext text text"
  	:maxWidth="360"
		:badges="[
			{ label: 'Tag 1', color: 'orange', outline: true, rounded: true },
			{ label: 'Tag 2', color: 'secondary', outline: true, rounded: true },
			{ label: 'Tag 3', color: 'primary', outline: true, rounded: true }
  	]"
  	@remove="onRemove"
  	@export="onExport"
	/>
  <q-page class="flex flex-center">
    <img
      alt="Quasar logo"
      src="~assets/quasar-logo-vertical.svg"
      style="width: 200px; height: 200px"
    />
  </q-page>
</template>

<script setup>
//
import { ref, onMounted } from 'vue'
import MeldeformularCard from 'src/components/MeldeformularCard.vue'

const hello = ref('loading...')

onMounted(async () => {
  try {
    const res = await fetch('/api/hello')
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    hello.value = await res.text()
    console.log('Antwort von back', hello.value)
  } catch (e) {
    console.error(e)
    hello.value = 'error'
  }
})

</script>
