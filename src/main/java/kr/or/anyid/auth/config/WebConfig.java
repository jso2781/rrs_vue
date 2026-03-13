package kr.or.anyid.auth.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {
	
	/**
	 *  application.properties에 등록해둔 것 가져오기
	 */
	@Autowired
	private ApplicationContext applicationContext;
	
	private static final String[] CLASSPATH_RESOURCE_LOCATIONS = {
		"classpath:/META-INF/resources/"
		, "classpath:/resources/"
		, "classpath:/static/"		
		, "classpath:/public/"
		, "classpath:/static/vendor/"
		, "classpath:/static/custom/"
	};

	
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {		
		registry
			.addResourceHandler("/**")
				.addResourceLocations(CLASSPATH_RESOURCE_LOCATIONS)
		;
	}
}
