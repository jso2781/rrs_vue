<template>
  <div class="hello">
    <h1>{{ msg }}</h1>
    <h3>로그인 되었습니다.</h3>
    <ul>
      <li><a href="#" target="_blank" rel="noopener" @click="logout">로그아웃</a></li>
    </ul>
  </div>
</template>

<script>
import {anyidAdaptor} from '@/api/utility'
import {mapState} from 'vuex'

export default {
  name: 'LoginMain'
  , computed: {
    ...mapState({
      sso: state => state.sso
    })
  }
  , mounted() {
    //this.init();
  }
  , methods: {
      logout() {
        console.log("logout.....");
        var adaptor = anyidAdaptor(this.sso);
        adaptor.ssoLogout('/main');
      }
  }
  , props: {
    msg: String
  }
}
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped>
h3 {
  margin: 40px 0 0;
}
ul {
  list-style-type: none;
  padding: 0;
}
li {
  display: inline-block;
  margin: 0 10px;
}
a {
  color: #42b983;
}
</style>
