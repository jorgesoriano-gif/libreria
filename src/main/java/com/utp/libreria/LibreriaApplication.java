package com.utp.libreria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class LibreriaApplication extends SpringBootServletInitializer {

	/** Punto de entrada cuando la aplicación se despliega como WAR en un Tomcat externo. */
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(LibreriaApplication.class);
	}

	public static void main(String[] args) {
		SpringApplication.run(LibreriaApplication.class, args);
	}

}
