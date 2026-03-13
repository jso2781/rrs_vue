<template>
  <div class="home">
    <img alt="Vue logo" src="../assets/logo.png">
    <HelloWorld msg="Welcome to Your Vue.js App"/>
  </div>
</template>

<script>
// @ is an alias to /src
import HelloWorld from '@/components/HelloWorld.vue'
import LoginMain from '@/components/LoginMain.vue'



export default {
  name: 'home'
  , components: {
    HelloWorld
	, LoginMain
  }
  , mounted() {
    //this.init();

  }
}
</script>
