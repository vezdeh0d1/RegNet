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
          <q-btn
            color="grey-7"
            round
            flat
            icon="more_vert"
            aria-label="Menü"
          >
            <q-menu cover auto-close>
              <q-list>
                <q-item clickable @click="$emit('change')">
                  <q-item-section>{{ changeLabel }}</q-item-section>
                </q-item>
                <q-item clickable @click="$emit('remove')">
                  <q-item-section>{{ removeLabel }}</q-item-section>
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

    <q-separator v-if="showBadges" />

    <q-card-actions
      v-if="showBadges"
      align="left"
      class="q-gutter-sm q-pa-md"
    >
      <slot name="badges">
        <q-badge
          v-for="(b, i) in badges"
          :key="i"
          v-bind="mergeBadgeProps(b)"
        />
      </slot>
    </q-card-actions>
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
  changeLabel: { type: String, default: 'Formular ändern' },
  removeLabel: { type: String, default: 'Formular löschen' },

  showBadges: { type: Boolean, default: true },

  badges: {
    type: Array,
    default: () => ([
      { outline: true, color: 'red',       label: 'Outline' },
      { outline: true, color: 'orange',    label: 'Outline' },
      { outline: true, color: 'secondary', label: 'Outline' }
    ])
  },

  badgeDefaults: {
    type: Object,
    default: () => ({})
  }
})

defineEmits(['change', 'remove'])

const cardStyle = computed(() => {
  const mw = typeof props.maxWidth === 'number'
    ? `${props.maxWidth}px`
    : String(props.maxWidth)
  return { width: '100%', maxWidth: mw }
})

const mergeBadgeProps = (item) => {
  return { ...props.badgeDefaults, ...item }
}
</script>

<style lang="sass" scoped>
.my-card
  width: 100%
</style>
