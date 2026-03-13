package kr.or.anyid.auth.api.integrate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.or.anyid.auth.api.integrate.service.PIDRelayService;

@RestController
@RequestMapping("/pid")
public class PIDRelayController {
	
	@Autowired
	private PIDRelayService pidRelayService;
	
	@RequestMapping("/accessInfo")
	void accInfo(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setCharacterEncoding("utf-8");
		response.setContentType("application/json");
		pidRelayService.accInfo(request, response);
	}
	
	@RequestMapping("/extract")
	void extract(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
		pidRelayService.extract(request, response);
	}
}
