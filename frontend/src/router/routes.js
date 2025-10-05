const routes = [
  {
    path: '/',
		redirect: '/login',
    // component: () => import('layouts/MainLayout.vue'),
    // children: [{ path: '', component: () => import('pages/IndexPage.vue') }],
  },
	{
		path: '/login',
    name: 'login',
    component: () => import('pages/LoginPage.vue'),
	},
	{
		path: '/register',
    name: 'register',
    component: () => import('pages/RegisterPage.vue'),
	},
	{
  path: '/login/admin/:userId',
  component: () => import('layouts/AdminLayout.vue'),
  meta: { role: 'ADMIN' },
  children: [
    { path: '', redirect: { name: 'admin-tab1' } },
    { path: 'tab1', name: 'admin-tab1', component: () => import('pages/AdminPages/AdminTab1.vue') },
    { path: 'tab2', name: 'admin-tab2', component: () => import('pages/AdminPages/AdminTab2.vue') },
    { path: 'tab3', name: 'admin-tab3', component: () => import('pages/AdminPages/AdminTab3.vue') }
  ]
},
{
  path: '/login/user/:userId',
  component: () => import('layouts/UserLayout.vue'),
  meta: { role: 'USER' },
  children: [
    { path: '', redirect: { name: 'user-tab1' } },
    { path: 'tab1', name: 'user-tab1', component: () => import('pages/UserPages/UserTab1.vue') },
    { path: 'tab2', name: 'user-tab2', component: () => import('pages/UserPages/UserTab2.vue') },
    { path: 'tab3', name: 'user-tab3', component: () => import('pages/UserPages/UserTab3.vue') }
  ]
},
{
  path: '/login/reporter/:userId',
  component: () => import('layouts/ReporterLayout.vue'),
  meta: { role: 'REPORTER' },
  children: [
    { path: '', redirect: { name: 'reporter-tab1' } },
    { path: 'tab1', name: 'reporter-tab1', component: () => import('pages/ReporterPages/ReporterTab1.vue') },
    { path: 'tab2', name: 'reporter-tab2', component: () => import('pages/ReporterPages/ReporterTab2.vue') },
    { path: 'tab3', name: 'reporter-tab3', component: () => import('pages/ReporterPages/ReporterTab3.vue') }
  ]
}
,
  // Always leave this as last one,
  // but you can also remove it
  {
    path: '/:catchAll(.*)*',
    component: () => import('pages/ErrorNotFound.vue'),
  },
]

export default routes

