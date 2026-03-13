package kr.or.anyid.auth.api.integrate.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Service
public class PIDRelayService extends AbstractService {

	@Autowired
	private ApplicationContext applicationContext;
	
	//private InputStream pidApiStream;
	
	@PostConstruct
	public void init(){
		super.init(applicationContext);
		/*
		try {
			pidApiStream = new FileInputStream(new File(settingPath + "META-INF/resources/pid/pid_api.json"));
		} catch (FileNotFoundException e) {
			
		} catch (IOException e) {
			
		}
		
		if(null == pidApiStream) pidApiStream = applicationContext.getClass().getClassLoader().getResourceAsStream("META-INF/resources/pid/pid_api.json");
		*/
		
	}
	
	public void accInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		final HttpSession _session = request.getSession();
		final String pidApiPath = "C:\\spring-boot\\workspace\\rrs_vue\\src\\main\\resources\\config\\pid\\pid_api.json";
		new kr.or.anyid.auth.access.AccessConfigurer(
			new kr.or.anyid.auth.access.DefaultPIDAccessor() {
				@Override
				public boolean isStore() {
					return true;
				}
				@Override
				public kr.or.anyid.auth.access.IAccessor store(Object value) throws Exception {
					Map<String, Object> anyidSession = new HashMap<String, Object> ();
					anyidSession.put("pid", value);
					_session.setAttribute("anyid", anyidSession);
					return this;
				}
				@Override
				public kr.or.anyid.auth.access.IAccessor writeBefore(Object writable) throws Exception {
					if(writable instanceof Map) {
						Map body = (Map)writable;
					}
					return this;
				}
			}
		)
		.build(
			kr.or.anyid.adaptor.core.utils.PropertiesManager.kdistConfigPath
			, pidApiPath
			, request.getInputStream()
			, response.getWriter()			
		)
		;
	}
	
	public String retStoredStated(HttpSession session) {
		if(null == session.getAttribute("anyid"))
			return "";

		Map<String, Object> anyid = (Map<String, Object>)session.getAttribute("anyid");
		if(null == anyid.get("pid"))
			return "";

		Map<String, Object> pid = (Map<String, Object>)anyid.get("pid");
		if(null == pid.get("state"))
			return "";

		return (String)pid.get("state");
	}
	
	public void extract(HttpServletRequest request, HttpServletResponse response) throws Exception{
		
		final HttpSession session = request.getSession();
		
		new kr.or.anyid.auth.extract.ExtractConfigurer(
			new kr.or.anyid.auth.extract.DefaultPIDExtractor() {
				@Override
				public boolean isHashed() {
					return true;
				}
				@Override
				public String hashed() {
					return request.getHeader("hashed");
				}
				@Override
				public boolean isStored() {
					return true;
				}
				@Override
				public Object retStored() {
					Map<String, Object> anyid = (Map<String, Object>)session.getAttribute("anyid");
					return (null == anyid.get("pid"))
						? null : anyid.get("pid")
					;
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
			, session.getId()
		)
		;
	}

	

}
