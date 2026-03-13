import Vue from 'vue'
import VueRouter from 'vue-router'
import Home from '../views/Home.vue'
//import Login from '../views/Login.vue'
import axios from "axios";

Vue.use(VueRouter)

const routes = [{
    path: '/',
    name: 'home',
    component: Home,
	/* beforeEnter: (to, from, next) => {
		reqUserInfo();
		next();
	},*/
  }
  , {
    path: '/login',
    name: 'Login',
	// route level code-splitting
	// this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: () => import(/* webpackChunkName: "about" */ '../views/Login.vue')
  }
  , {
    path: '/about',
    name: 'about',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: () => import(/* webpackChunkName: "about" */ '../views/About.vue'),
	/* beforeEnter: (to, from, next) => {
		reqUserInfo();
		next();
	},*/
  }
]

const router = new VueRouter({
	routes
});

var reqUserInfo = async function() {	
	
	var txValue = "";		
	try {
		txValue = new URLSearchParams(window.location.search).get('tx');		
	} finally {
		console.log('tx 파라미터가 URL에 존재하지 않습니다.');
	}	
	
	const res =await axios.get("/api/userinfo", {
	    //params: {msg: "Index..."},
		params:{tx : txValue},
	    timeout: 1000
	});
	
	router.$store.commit('userinfo', res.data);
	
	//return res.data;
}

router.beforeEach((to, from, next) => {
	//if (to.name !== 'Login' && !isAuthenticated) next({ name: 'Login' })
	reqUserInfo();
	console.log("router.beforeEach");
	//var res = reqUserInfo();
	//console.log(res);
	//console.log(router.app);
	//if(!!router.$store) router.$store.commit('ssod', res.data);
	next();
})

/*
router.beforeEach((to, from, next) => {
  //console.log(res);
  //next();
})
*/

export default router
