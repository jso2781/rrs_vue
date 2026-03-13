package kr.or.anyid.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"kr.or.anyid"})
public class RrsApplication{
	public static void main(String[] args) {
		SpringApplication.run(RrsApplication.class, args);
	}
}
