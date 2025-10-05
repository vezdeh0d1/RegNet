<template>
  <q-layout view="hHh lpR fFf">
    <q-header elevated class="bg-primary text-white">
      <q-toolbar>
        <q-toolbar-title>Admin</q-toolbar-title>
        <q-space />
        <q-btn flat dense icon="logout" @click="logout" />
      </q-toolbar>

      <q-tabs align="left">
        <q-route-tab :to="{ name: 'admin-tab1' }" label="Meldeformulare" />
        <q-route-tab :to="{ name: 'admin-tab2' }" label="Objekte" />
      </q-tabs>
    </q-header>

    <q-page-container>
      <router-view v-slot="{ Component }">
        <keep-alive include="AdminTab1,AdminTab2,AdminTab3">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const logout = () => {
  localStorage.removeItem('token')
  router.replace('/login')
}
</script>

