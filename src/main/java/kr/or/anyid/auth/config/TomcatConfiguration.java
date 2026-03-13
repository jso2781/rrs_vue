package kr.or.anyid.auth.config;

import java.net.UnknownHostException;

import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "tomcat.staticResourceCustomizer.enabled", matchIfMissing = true)
public class TomcatConfiguration {
	@Bean
	public WebServerFactoryCustomizer<WebServerFactory> staticResourceCustomizer() {
		return new WebServerFactoryCustomizer<WebServerFactory>() {
			@Override
			public void customize(WebServerFactory factory) {
				if (factory instanceof TomcatServletWebServerFactory) {
					TomcatServletWebServerFactory tomcat = (TomcatServletWebServerFactory) factory;
					tomcat.addContextCustomizers(
						new org.springframework.boot.web.embedded.tomcat.TomcatContextCustomizer() {
							@Override
							public void customize(Context context) {
								
								SecurityConstraint securityConstraint = new SecurityConstraint();								
							//	securityConstraint.setUserConstraint("CONFIDENTIAL");   
							    securityConstraint.setUserConstraint("NONE");
								SecurityCollection collection = new SecurityCollection();
								collection.addPattern("/*");
								securityConstraint.addCollection(collection);
								context.addConstraint(securityConstraint);
								
								//context.addLifecycleListener(new JSPStaticResourceConfigurer(context));
							}
						}
					);
					
					try {
						tomcat.addAdditionalTomcatConnectors(
							httpToHttpsRedirectConnector(80)
							//, httpToHttpsRedirectConnector(8081)
						);
					} catch(UnknownHostException unknownHostException) {
						System.out.println(unknownHostException.getLocalizedMessage());
					}
				}
			}
		};
	}
	
	private Connector httpToHttpsRedirectConnector(int port) throws UnknownHostException {
		Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
		connector.setScheme("http");
		connector.setPort(port);
		connector.setSecure(false);
		connector.setRedirectPort(443);
		//AbstractProtocol<?> protocolHandler = (AbstractProtocol<?>)connector.getProtocolHandler();
		//protocolHandler.setAddress(InetAddress.getByName("127.0.0.1"));
		//protocolHandler.setAddress(InetAddress.getByName("192.168.50.125"));
		return connector;
	}
}
