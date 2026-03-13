package kr.or.anyid.auth.api.integrate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.or.anyid.auth.api.integrate.service.VrsRelayService;

@RestController
@RequestMapping("/vrs")
public class VrsRelayController {
	
	@Autowired
	private VrsRelayService vrsService;
	
	@RequestMapping("/extract")
	void fincertExtract(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setContentType("application/json");
		response.setCharacterEncoding("utf-8");
		vrsService.extract(request, response);
	}
}
