package kr.or.anyid.auth.api.integrate.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class EsignRelayService extends AbstractService {

	@Autowired
	private ApplicationContext applicationContext;
	
	//private InputStream providerKeyStream;
	
	@PostConstruct
	public void init(){
		super.init(applicationContext);
		
		/*
		try {
			providerKeyStream = new FileInputStream(new File(settingPath + "/META-INF/resources/esign/provider-key.json"));
		} catch (FileNotFoundException e) {
			
		} catch (IOException e) {
			
		}
		
		if(null == providerKeyStream) providerKeyStream = applicationContext.getClass().getClassLoader().getResourceAsStream("/META-INF/resources/esign/provider-key.json");
		*/
	}
	
	public void accessInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setHeader("Access-Control-Allow-Credentials", "true");
		response.setHeader("Access-Control-Allow-Methods", "*");
		response.setHeader("Access-Control-Allow-Headers", "x-requested-with, origin, content-type, accept, hashed");
		response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
		response.setHeader("Access-Control-Max-Age", "3600");
		
		if("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return;
		}
		
	//	final String esignKeyPath = "C:\\spring-boot\\workspace\\rrs_vue\\src\\main\\resources\\config\\esign\\provider-key.json";
	    // 2026.03.09 PSJ 추가 ㅛ
	    final String esignKeyPath = "/workspace/ca-anyid/src/main/resources/config/esign/provider-key.json";

		response.setContentType("application/json");
		
		// 문자열로 변환
		System.out.println("EsignRelayService InputStream 값 확인");
//		StringBuilder sb = new StringBuilder();
//		try (BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8))) {
//		    String line;
//		    while ((line = br.readLine()) != null) {
//		        sb.append(line).append("\n");
//		    }
//		}
		
//		System.out.println("Request Body: " + sb.toString());
		
		 
		new kr.or.anyid.auth.access.AccessConfigurer(
			new kr.or.anyid.auth.access.DefaultEsignAccessor(){}
		)
		.build(
			esignKeyPath
			, request.getInputStream()
			, response.getWriter()
		)
		;
	}
	
	public void extractInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		new kr.or.anyid.auth.extract.ExtractConfigurer(
			new kr.or.anyid.auth.extract.DefaultEsignExtractor() {
				@Override
				public String type() {
					return "relay"; //01: 설치형(install), 02: 중계형(relay)
				}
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
