package kr.or.anyid.auth.web.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class IndexController {

	@GetMapping(value = "/")
	public String index() {
		return "redirect:/main";
	}
	
 
//	@GetMapping(value = {"/main","/main/**"}) // 20260308 psj 추가
   @GetMapping(value = "/main")  
    public String main() {
		return "thymeleaf/main/index";
	}
	
	@GetMapping(value = "/loginPage")
	public void login(HttpServletRequest request, HttpServletResponse response) throws Exception {
		
		response.sendRedirect(
			String.format(
				"%s/main%s%s"
				, "/".equalsIgnoreCase(request.getContextPath()) ? "" : request.getContextPath()
				, StringUtils.isEmpty(request.getQueryString()) ? "" : ("?" + request.getQueryString())
				, "#/login"
			)
		);
	}
}
