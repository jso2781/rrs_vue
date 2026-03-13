<template>
  <div id="app">
    <div>{{ message }}</div>
    <div id="nav">
      <router-link to="/">Home</router-link> |
	  <a :href='loginInfo("isLogin")' @click="loginInfo('doLogin')" v-text="loginInfo('getLoginLabel')"></a> |
      <router-link to="/about">About</router-link>
	  
    </div>
	
    <router-view/>
  </div>
</template>

<script>
import {mapState} from 'vuex'
import {anyidAdaptor} from '@/api/utility'

export default {
  computed: {
    ...mapState({
      sso: state => state.sso
	  , userinfo: state => state.userinfo
    })
  }
  , mounted : function() {
    this.load();
  }
  , methods : {
	load: function() {
	      this.apiInit();
	    }
	, async apiInit() {
	      try {
	        var target = this;
	        const res = await this.$axios.get("/api/sso", {});
	        target.$store.commit('sso', res.data);
	      } catch(err) {
	        alert("response >>" + err);
	      }
	    }
    , login() {
      console.log(this.sso);
      var adaptor = anyidAdaptor(this.sso);
      adaptor.ssoLoginPage('/main', '');
    }
    , logout() {
      var adaptor = anyidAdaptor(this.sso);
      adaptor.ssoLogout('/main');
    }
	, isLogin() {
		return false;
	}
	, loginInfo(act, flag) {
		
		console.log("loginInfo ===> act: " + act + ", flag:" + flag);
		
		switch(act) {
		case "isLogin":
			return (!this.userinfo.NI) ? "#/login" : "#/logout";
		case "getLoginLabel":
			return (!this.userinfo.NI) ? "Login" : "Logout";
		case "doLogin":
			return (!this.userinfo.NI) ? this.login() : this.logout();
		}
	}
	
  }
}
</script>

<style>
@import "./styles/common.css";
@import "./styles/site_common.css";
</style>
