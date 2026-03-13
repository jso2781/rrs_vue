import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import { loadScript } from "vue-plugin-load-script";
import axios from "axios";

//axios.defaults.baseURL = '/api/user/v1.0'; 
//axios.defaults.baseURL = 'https://ecu.any-id.kr:443'; 
//axios.defaults.baseURL = '';
axios.defaults.baseURL = '/anyid';

Vue.config.productionTip = false
Vue.prototype.$loadScript = loadScript;
Vue.prototype.$axios = axios;
//Vue.prototype.$basePath = '/main/';

router.$store = store;

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
