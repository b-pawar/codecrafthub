package com.codecrafthub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * CodeCraftHubApplication.java — The entry point of the Spring Boot app.
 *
 * This is the first class Java executes when you run the application.
 *
 * @SpringBootApplication — a shortcut for three annotations combined:
 * @Configuration — this class can define Spring beans (@Bean methods)
 * @EnableAutoConfiguration — Spring Boot automatically sets up the app
 *                          (embedded Tomcat, Jackson, etc.)
 * @ComponentScan — Spring scans this package (com.codecrafthub) and all
 *                sub-packages to find @Service, @RestController, etc.
 */
@SpringBootApplication
public class CodeCraftHubApplication {

	/**
	 * main() — Java's standard entry point. SpringApplication.run() bootstraps the
	 * entire Spring Boot application: 1. Creates the Spring application context 2.
	 * Starts the embedded Tomcat server on port 8080 3. Registers all controllers,
	 * services, and beans
	 */
	public static void main(String[] args) {
		SpringApplication.run(CodeCraftHubApplication.class, args);
	}

	// ---------------------------------------------------------------
	// Bean Configuration
	// ---------------------------------------------------------------

	/**
	 * Tells Spring to manage this ObjectMapper instance. Any class that needs
	 * ObjectMapper (like CourseService) will receive THIS exact instance via
	 * constructor injection.
	 *
	 * Why do we need a custom ObjectMapper?
	 *
	 * By default, Jackson doesn't know how to handle Java 8 date/time types like
	 * LocalDate and LocalDateTime. We need to: 1. Register JavaTimeModule — adds
	 * support for java.time.* types 2. Disable WRITE_DATES_AS_TIMESTAMPS — forces
	 * dates to be written as "2026-09-01" strings instead of [2026, 9, 1] arrays
	 */
	@Bean
	ObjectMapper objectMapper() {
		ObjectMapper mapper = new ObjectMapper();

		// Step 1 — Register the Java 8 date/time module
		mapper.registerModule(new JavaTimeModule());

		// Step 2 — Write dates as ISO strings, not numeric arrays
		mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

		return mapper;
	}
}
