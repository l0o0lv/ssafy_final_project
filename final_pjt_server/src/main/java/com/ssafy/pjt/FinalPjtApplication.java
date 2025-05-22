package com.ssafy.pjt;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
		servers = {
				@Server(url = "/", description = "Default Server URL"),
				@Server(url = "http://13.124.54.45:8080", description = "EC2 Server URL")})
@SpringBootApplication
public class FinalPjtApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinalPjtApplication.class, args);
	}

}
