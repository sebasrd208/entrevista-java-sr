package com.example.discovery;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DiscoveryServerApplicationTests {

	@LocalServerPort
	private int port;

	@Autowired
	private Environment environment;

	@Test
	void contextLoads() {
		assertNotNull(environment);
	}

	@Test
	void configuracionEureka_DebeEstarEnModoStandalone() {

		assertEquals(
				"DiscoveryServer",
				environment.getProperty("spring.application.name")
		);

		assertEquals(
				"localhost",
				environment.getProperty("eureka.instance.hostname")
		);

		assertEquals(
				Boolean.FALSE,
				environment.getProperty(
						"eureka.client.register-with-eureka",
						Boolean.class
				)
		);

		assertEquals(
				Boolean.FALSE,
				environment.getProperty(
						"eureka.client.fetch-registry",
						Boolean.class
				)
		);

		assertEquals(
				Boolean.TRUE,
				environment.getProperty(
						"eureka.server.enable-self-preservation",
						Boolean.class
				)
		);
	}

	@Test
	void eurekaApi_DebeResponderCorrectamente() throws Exception {

		HttpClient client = HttpClient.newHttpClient();

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(
						"http://127.0.0.1:" + port + "/eureka/apps"
				))
				.header("Accept", "application/json")
				.GET()
				.build();

		HttpResponse<String> response = client.send(
				request,
				HttpResponse.BodyHandlers.ofString()
		);

		assertEquals(200, response.statusCode());
		assertNotNull(response.body());
		assertFalse(response.body().isBlank());
	}
}
