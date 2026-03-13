module.exports = {
	outputDir: './../main/resources/static/main',
	publicPath: '/anyid/main/', //  이렇게 변경
	configureWebpack: {
    output: { // 빌드시마다 js파일명 변경
      filename: 'js/[name].js',
      chunkFilename: 'js/[id].js' 
    }
    /*resolve: {
      alias: {       
        '@': path.join(__dirname, 'src/')     
      }
    }*/
  },
  chainWebpack: config => {
      config.module
      .rule('images')
      .test(/\.(png|jpe?g|gif|webp)(\?.*)?$/)
      .use('url-loader')
      .loader('url-loader')
      .options({
        name: 'img/[name].[ext]'
      });
    },
    productionSourceMap: false,
	css: {
		extract: { 
	      ignoreOrder: true,
	      filename: 'css/[name].css',
	      chunkFilename: 'css/[name]-chunk.css', 
	    }
		/*, loaderOptions: {
	      sass: {
	        prependData: '@import \'~@/assets/scss/vuetify/variables\''
	      },
	      scss: {
	        prependData: '@import \'~@/assets/scss/vuetify/variables\';'
	      }
	    }
		*/
	  }
	, devServer: {
        proxy: {
            '/data': {
//                target: 'http://localhost:8080',
				target: 'https://dev.drugsafe.or.kr:443',
                changeOrigin: true,
//                pathRewrite: {
//                    '^/data': ''
//                }
            }
        }
    }
}