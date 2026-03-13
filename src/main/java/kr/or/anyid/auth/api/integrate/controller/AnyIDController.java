package kr.or.anyid.auth.api.integrate.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kr.or.anyid.auth.AnyidAuth;

@RestController
@RequestMapping("/api")
public class AnyIDController {
	
	@RequestMapping("/init")
	void init(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Map<String, Object> result = new HashMap<String, Object>();
		
		AnyidAuth anyidcert = new AnyidAuth();
		
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
		
		String txId = request.getParameter("tx");
		
		result.put("cfg", "/".equalsIgnoreCase(request.getContextPath()) ? "" : request.getContextPath() + "/config/config.anyidc.json");
		result.put("txId", txId);
		result.put("tag", txId);
		result.put("lvl", 3);
		result.put("bypass", 0);
		result.put("theme", "4.2.2");
		result.put("toggle", true);
		
		anyidcert.writeValueAsString(response.getWriter(), result);
	}
	
	@RequestMapping("/sso")
	void sso(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Map<String, Object> result = new HashMap<String, Object>();
	
		AnyidAuth anyidcert = new AnyidAuth();
	
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
	
		result.put("mt", request.getParameter("mt"));
		result.put("portalJoinUri", request.getParameter("portalJoinUri"));
		result.put("ssoByPass", 0);
		result.put("agencyContextPath", ("/".equalsIgnoreCase(request.getContextPath()) ? "" : request.getContextPath()));
	
		anyidcert.writeValueAsString(response.getWriter(), result);
	}
	
	@RequestMapping("/userinfo")
	void userinfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Map<String, Object> result = new HashMap<String, Object>();
	
		AnyidAuth anyidcert = new AnyidAuth();
	
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
	
		HttpSession session = request.getSession();
		
		if(null != session) {
			Map<String, Object> anyidSession = (Map<String, Object>)session.getAttribute("anyid");
			if(null != anyidSession) {
				Map<String, Object> userInfo = (Map<String, Object>)anyidSession.get("sso");
				result.putAll(userInfo);
			}
		}
		
		anyidcert.writeValueAsString(response.getWriter(), result);
	}
}
