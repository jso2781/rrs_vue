<template>
	<div id="container">
		<!-- 컨텐츠 영역 -->
		<div class="auth-inner type-short">
			<div class="page-title-wrap">
				<h2 class="h-tit">로그인 방식을 선택해주세요.</h2>
				<p class="h-txt">정부 통합로그인은 한 번의 로그인으로 연계된 모든 공공 웹서비스를 이용할 수 있는 인증 서비스입니다.</p>
			</div>
			<!-- 컨텐츠 영역 -->

			<div class="conts-area login-type">
				<div id="anyidc"></div>
				<!-- 본인인증방식 선택 -->
				<div class="certify-sel-wrap type-arrow">
					<div class="tit-wrap">
						<h3 class="certify-opt-tit">이용기관 로그인</h3>
					</div>
					<ul class="certify-type">
						<li class="onepass">
							<a href="#" class="login-link open-pop" data-target="UI_POT_01_107_wp">
								<h4 class="type-tit">디지털<br class="pc-hide">원패스</h4>
								<p class="type-desc pc-only">하나의 아이디로 디지털원패스를 적용한 여러 전자정부 서비스를 이용할 수 있는 편리한 로그인 서비스 입니다.</p>
							</a>
						</li>
						<li class="id">
							<a href="#" class="login-link open-pop" data-target="UI_POT_01_107_wp">
								<h4 class="type-tit">아이디 <br class="pc-hide">로그인</h4>
								<p class="type-desc pc-only">정부24 회원가입시 등록한 아이디와 비밀번호를 이용하여 로그인하는 서비스입니다.</p>
							</a>
						</li>
						<li class="guest">
							<a href="#" class="login-link open-pop" data-target="UI_POT_01_107_wp">
								<h4 class="type-tit">비회원 <br class="pc-hide">로그인</h4>
								<p class="type-desc pc-only">회원가입없이 본인확인절차만으로 이용하는 서비스이며, 이용서비스에 따라 본인인증(인증서)절차가 필요합니다.</p>
							</a>
						</li>
					</ul>
				</div>

				<!-- //본인인증방식 선택 -->
			</div>
			<!-- //컨텐츠 영역 -->
		</div>
		<!-- //컨텐츠 영역 -->
	</div>
</template>

<script>
// @ is an alias to /src
import {anyidAdaptor} from '@/api/utility'
import {mapState} from 'vuex'

export default {
  name: 'login'
  , computed: {
	...mapState({
	  sso: state => state.sso
	})
  }
  , mounted() {
	this.init();
  }
  , methods: {
	init() {
		var target = this;
		//this.loadCss("/anyid/css/app.css");
		this.loadCss(this.$axios.defaults.baseURL + "/core/css/app.css");
		this.loadScript(function(){
			AnyidC.LOAD_MODULE(Object.assign({
			/*routeMode : "history"		// url 뒤 #없이 사용하고 싶을 때 해당 옵션 추가 
			,*/contextRoot : location.pathname,  // "/login" // 경로를 지정할 수 있는 옵션
    success: function(data) {
				var adaptor = anyidAdaptor(target.sso);
				adaptor.success(data);
		  	}
		  	, fail: function(err) {
				console.log("err : " + err);
		  	}
		  	, log: function(data) {
				console.log("log : " + data);
		  	}
		}, target.config));
		
	});
		this.apiInit();
	}
	, async apiInit() {
		
		var txValue = "";		
		try {			
			txValue = new URLSearchParams(window.location.search).get('tx');			
		} finally {
			console.log('tx 파라미터가 URL에 존재하지 않습니다.');
		}		
		
		try {
			var target = this;
			const res = await this.$axios.get("/api/init", {
				params:{tx : txValue}
			});
			target.config = res.data;				
		} catch(err) {
			alert("response >>" + err);
		}
	}
	, loadCss(item) {
	  var linkElement = document.createElement('link');
	  linkElement.rel = "stylesheet";
	  linkElement.type = "text/css";
	  linkElement.href = item;
	  document.getElementsByTagName("head")[0].appendChild(linkElement);
	}
	, async loadScript(callback) {
	  var scripts = [
		"/core/js/manifest.js"
		, "/core/js/vendor.js"
		, "/core/js/app.js"
	  ];
	  for(let i = 0; i < scripts.length; i++) {
		//await this.$loadScript(scripts[i]);
		await this.$loadScript(this.$axios.defaults.baseURL + scripts[i]);
	  }
	  callback();
	}
  }
  , data : function() {
	return {
	  config : null
	}
  }
}
</script>

