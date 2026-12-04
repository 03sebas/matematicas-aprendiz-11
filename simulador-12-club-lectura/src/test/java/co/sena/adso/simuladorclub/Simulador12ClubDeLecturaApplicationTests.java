package co.sena.adso.simuladorclub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Simulador12ClubDeLecturaApplicationTests {

	@Autowired
	private RestClient proveedorRestClient;

	@Value("${server.port}")
	private String serverPort;

	@Value("${proveedor.url}")
	private String proveedorUrl;

	@Test
	void contextLoads() {
		assertNotNull(proveedorRestClient);
		assertEquals("8081", serverPort);
		assertEquals("http://localhost:8080", proveedorUrl);
	}

}
