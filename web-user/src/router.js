import { createRouter, createWebHistory } from 'vue-router'
import Home from './components/Home.vue'
import Login from './components/Login.vue'
import Register from './components/Register.vue'
import PersonalCenter from './components/PersonalCenter.vue'
import VideoCreate from './components/VideoCreate.vue'
import VodUpload from './components/VodUpload.vue'
import PreviewVideoUpload from './components/PreviewVideoUpload.vue'
import MaterialVideoUpload from './components/MaterialVideoUpload.vue'
import VideoManagement from './components/VideoManagement.vue'
import Activity from './components/Activity.vue'
import Community from './components/Community.vue'
import UserList from './components/UserList.vue'
import Profile from './components/Profile.vue'
import RouteUpload from './components/RouteUpload.vue'
import NewRoute from './components/NewRoute.vue'
import CreateActivity from './components/CreateActivity.vue'
import ActivityDetail from './components/ActivityDetail.vue'
import ForumDetail from './components/ForumDetail.vue'
import RouteDetail from './components/RouteDetail.vue'
import Course from './components/Course.vue'
import Audit from './components/Audit.vue'
import CreateRoute from './components/CreateRoute.vue'
import VolunteerCenter from './components/VolunteerCenter.vue'
import Route from './components/Route.vue'


const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/personal',
    name: 'PersonalCenter',
    component: PersonalCenter
  },
  {
    path: '/personalcenter',
    redirect: '/personal'
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile
  },
  {
    path: '/video-create',
    name: 'VideoCreate',
    component: VideoCreate
  },
  {
    path: '/videocreate',
    redirect: '/video-create'
  },
  {
    path: '/vod-upload',
    name: 'VodUpload',
    component: VodUpload
  },
  {
    path: '/preview-video-upload',
    name: 'PreviewVideoUpload',
    component: PreviewVideoUpload
  },
  {
    path: '/material-video-upload',
    name: 'MaterialVideoUpload',
    component: MaterialVideoUpload
  },
  {
    path: '/video-management',
    name: 'VideoManagement',
    component: VideoManagement
  },

  {
    path: '/activity',
    name: 'Activity',
    component: Activity
  },
  {
    path: '/community',
    name: 'Community',
    component: Community
  },
  {
    path: '/user-list',
    name: 'UserList',
    component: UserList
  },
  {
    path: '/route-upload',
    name: 'RouteUpload',
    component: RouteUpload
  },
  {
    path: '/new-route',
    name: 'NewRoute',
    component: NewRoute
  },
  {
    path: '/create-activity',
    name: 'CreateActivity',
    component: CreateActivity
  },
  {
    path: '/activity-detail/:id',
    name: 'activity-detail',
    component: ActivityDetail
  },
  {
    path: '/forum-detail/:id',
    name: 'forum-detail',
    component: ForumDetail
  },
  {
    path: '/route-detail/:kmlName/:id',
    name: 'route-detail',
    component: RouteDetail
  },
  {
    path: '/course',
    name: 'Course',
    component: Course
  },
  {
    path: '/audit',
    name: 'Audit',
    component: Audit
  },
  {
    path: '/create-route',
    name: 'CreateRoute',
    component: CreateRoute
  },
  {
    path: '/volunteer-center',
    name: 'VolunteerCenter',
    component: VolunteerCenter
  },
  {
    path: '/route',
    name: 'Route',
    component: Route
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router 