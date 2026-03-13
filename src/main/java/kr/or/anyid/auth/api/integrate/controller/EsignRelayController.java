package kr.or.anyid.auth.api.integrate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.or.anyid.auth.api.integrate.service.EsignRelayService;

@RestController
@RequestMapping("/esign")
public class EsignRelayController {
	@Autowired
	private EsignRelayService esignRelayService;
	
	@RequestMapping("/accessInfo")
	void esignAccessInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {

		System.out.println("########### 20260309 ########");

		response.setCharacterEncoding("utf-8");
		response.setContentType("application/json");
		esignRelayService.accessInfo(request, response);
	}
	
	@RequestMapping("/extractInfo")
	void esignExtractInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
		esignRelayService.extractInfo(request, response);
	}
}
