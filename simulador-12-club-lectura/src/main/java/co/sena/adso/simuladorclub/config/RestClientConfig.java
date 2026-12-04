
package co.sena.adso.simuladorclub.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    public static final Duration TIMEOUT_PROVEEDOR = Duration.ofSeconds(2);

    @Bean
    public RestClient proveedorRestClient(
            RestClient.Builder builder,
            @Value("${proveedor.url}") String proveedorUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(TIMEOUT_PROVEEDOR);
        requestFactory.setReadTimeout(TIMEOUT_PROVEEDOR);

        return builder
                .baseUrl(proveedorUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
