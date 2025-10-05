<template>
  <div class="window-height window-width row justify-center items-center q-pa-md">
    <q-card style="width: 100%; max-width: 360px">
      <q-card-section class="text-h6 text-center">Anmeldung</q-card-section>
      <q-separator />

      <q-form class="q-pa-md" @submit.prevent="onSubmit">
        <q-input v-model="login" label="Benutzername" outlined rounded dense :rules="[req]" autocomplete="username" class="q-mb-md"/>

        <q-input
          v-model="password"
          :type="showPass ? 'text' : 'password'"
          label="Passwort"
          outlined
          rounded
          dense
          :rules="[req]"
          autocomplete="current-password"
        >
          <template #append>
            <q-icon
              :name="showPass ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="showPass = !showPass"
            />
          </template>
        </q-input>

        <q-btn type="submit" label="Anmelden" color="primary" class="q-mt-lg full-width" unelevated rounded no-caps/>
      </q-form>

      <q-separator />
      <q-card-section class="text-caption text-center">
        <span>Kein Konto?</span>
        <router-link to="/register" class="q-ml-xs text-primary" style="text-decoration: none;">
          Registrieren
        </router-link>
      </q-card-section>
    </q-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { LocalStorage, useQuasar } from 'quasar'

const $q = useQuasar()
const login = ref('')
const password = ref('')
const showPass = ref(false)
const req = v => !!v || 'Pflichtfeld'
const router = useRouter()

const onSubmit = async () => {
  try {
    const basic = 'Basic ' + btoa(`${login.value}:${password.value}`)

    const res = await fetch('/api/login', {
      method: 'GET',
      headers: { Authorization: basic }
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)

    let data
    try { data = await res.json() } catch { throw new Error('Invalid JSON from /api/login') }
    if (data?.error) throw new Error(data.error)

    LocalStorage.set('basicAuth', basic)
    if (data?.userID)   LocalStorage.set('userID', data.userID)
    if (data?.username) LocalStorage.set('username', data.username)

    let roleNorm = data?.role
    if (!roleNorm) {
      const r0 = Array.isArray(data?.roles) ? data.roles[0] : null
      roleNorm = r0 ? r0.replace(/^ROLE_/, '').toLowerCase() : 'user'
    }
    LocalStorage.set('role', roleNorm)

    let target = data?.targetPath
    if (!target) {
      const userID = data?.userID ?? 0
      target = `/login/${roleNorm}/${userID}`
    }

    console.log('[login] data:', data, '→ target:', target)
    await router.push(target || '/')
  } catch (err) {
    console.error('[login] failed:', err)
    $q.notify({ type: 'negative', message: 'Falscher Benutzername oder Passwort' })
  }
}
</script>
