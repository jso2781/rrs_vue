import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    sso: {}
	, userinfo: {}
  },
  mutations: {
    sso(state, data) {		
		// 브라우저 개발자도구에서 데이터 확인 용 개발완료 후 주석처리
		console.log("sso data : ");		
		console.log(data);
		state.sso = data;
    }
	, userinfo(state, data) {		
		// 브라우저 개발자도구에서 데이터 확인 용 개발완료 후 주석처리
		console.log("userinfo data : ");
		console.log(data);
		state.userinfo = data;
	}
  },
  actions: {
  },
  modules: {
  }
})

