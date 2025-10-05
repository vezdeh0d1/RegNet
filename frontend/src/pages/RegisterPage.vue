<template>
  <div class="window-height window-width row justify-center items-center q-pa-md">
    <q-card class="auth-card">
      <q-card-section class="text-h6 text-center">Registrierung</q-card-section>
      <q-separator />

      <q-form class="q-pa-md" @submit.prevent="onRegister">
        <div class="row q-col-gutter-md">
          <div class="col-12 col-sm-6">
            <q-input
              v-model="firstName"
              label="Vorname"
              type="text"
              outlined
              rounded
              dense
              :rules="[req]"
              autocomplete="given-name"
              class="q-mb-md"
            />
          </div>

          <div class="col-12 col-sm-6">
            <q-input
              v-model="lastName"
              label="Nachname"
              type="text"
              outlined
              rounded
              dense
              :rules="[req]"
              autocomplete="family-name"
              class="q-mb-md"
            />
          </div>
        </div>

        <q-input
          v-model="email"
          label="E-Mail"
          type="email"
          outlined
          rounded
          dense
          :rules="[req, isEmail]"
          autocomplete="email"
          class="q-mb-md"
        />

        <q-input
          v-model="address"
          label="Adresse"
          type="textarea"
          autogrow
          outlined
          rounded
          dense
          :rules="[req]"
          autocomplete="street-address"
          class="q-mb-md"
        />

        <q-input
          v-model="password"
          :type="showPass1 ? 'text' : 'password'"
          label="Passwort"
          outlined
          rounded
          dense
          :rules="[req]"
          autocomplete="new-password"
          class="q-mb-md"
        >
          <template #append>
            <q-icon
              :name="showPass1 ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="showPass1 = !showPass1"
            />
          </template>
        </q-input>

        <q-input
          v-model="password2"
          :type="showPass2 ? 'text' : 'password'"
          label="Passwort bestätigen"
          outlined
          rounded
          dense
          :rules="[req, samePass]"
          autocomplete="new-password"
        >
          <template #append>
            <q-icon
              :name="showPass2 ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="showPass2 = !showPass2"
            />
          </template>
        </q-input>

        <q-btn
          type="submit"
          label="Registrieren"
          color="primary"
          class="q-mt-lg full-width"
          unelevated
          rounded
          no-caps
        />
      </q-form>

      <q-separator />
      <q-card-section class="text-caption text-center">
        <span>Schon ein Konto?</span>
        <router-link to="/login" class="q-ml-xs text-primary" style="text-decoration: none;">
          Anmelden
        </router-link>
      </q-card-section>
    </q-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'

const $q = useQuasar()
const router = useRouter()

const firstName = ref('')
const lastName = ref('')
const email = ref('')
const address = ref('')
const password = ref('')
const password2 = ref('')
const showPass1 = ref(false)
const showPass2 = ref(false)

const req = v => !!String(v || '').trim() || 'Pflichtfeld'
const isEmail = v => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v || '') || 'Ungültige E-Mail'
const samePass = () => (password.value === password2.value) || 'Passwörter stimmen nicht überein'

const onRegister = async () => {
  if (![firstName.value, lastName.value, email.value, address.value, password.value, password2.value].every(v => String(v || '').trim())) {
    $q.notify({ type: 'negative', message: 'Bitte alle Pflichtfelder ausfüllen' })
    return
  }
  if (!isEmail(email.value, true)) {
    $q.notify({ type: 'negative', message: 'Ungültige E-Mail' })
    return
  }
  if (password.value !== password2.value) {
    $q.notify({ type: 'negative', message: 'Passwörter stimmen nicht überein' })
    return
  }

  try {
    const res = await fetch('/api/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        firstName: firstName.value.trim(),
        lastName: lastName.value.trim(),
        email: email.value.trim(),
        address: address.value.trim(),
        password: password.value
      })
    })

    let data
    try { data = await res.json() } catch { throw new Error('Invalid JSON from /api/register') }
    if (!res.ok || data?.error) throw new Error(data?.error || `HTTP ${res.status}`)

    $q.notify({ type: 'positive', message: 'Registrierung erfolgreich. Bitte anmelden.' })
    await router.push('/login')
  } catch (err) {
    console.error('[register] failed:', err)
    $q.notify({ type: 'negative', message: err.message || 'Registrierung fehlgeschlagen' })
  }
}
</script>

<style scoped>
.auth-card {
  width: 100%;
  max-width: 360px;
}
</style>
