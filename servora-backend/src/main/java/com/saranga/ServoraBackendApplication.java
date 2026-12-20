package com.saranga;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "Servora Backend application" ,
				description = "Multi-Business Service Booking & Management Platform"
		),
		servers = @Server(
				url = "http://localhost:8080",
				description = "This application is deployed on local server"
		)
)
public class ServoraBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServoraBackendApplication.class, args);
	}

}
