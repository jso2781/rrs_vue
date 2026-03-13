package kr.or.anyid.auth.api.integrate.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class VrsRelayService extends AbstractService {

	@Autowired
	private ApplicationContext applicationContext;
	
	@PostConstruct
	public void init(){
		super.init(applicationContext);
		
	}
	
	public void extract(HttpServletRequest request, HttpServletResponse response) throws Exception {
		new kr.or.anyid.auth.extract.ExtractConfigurer(
			new kr.or.anyid.auth.extract.DefaultVrsExtractor() {
				@Override
				public boolean isHashed() {
					return true;
				}
				@Override
				public String hashed() {
					return request.getHeader("hashed");
				}
				@Override
				public kr.or.anyid.auth.extract.IExtractor writeSsobExtensions(Object writable) throws Exception {
					if(writable instanceof Map) {
						Map ssob = (Map)writable;
						ssob.put("clientIp", clientIP(request));
					}
					return this;
				}
			}
		)
		. build(
			kr.or.anyid.adaptor.core.utils.PropertiesManager.kdistConfigPath
			, request.getInputStream()
			, response.getWriter()
		)
		;
	}

}
