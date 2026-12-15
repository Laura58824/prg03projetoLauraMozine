package br.com.ifba.gestaoanimal.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

// Cria o WebClient usado para consumir a API pública do ViaCEP (consulta de endereço pelo CEP).
// A URL-base vem do application.properties, então dá para trocar sem mexer no código.
@Configuration
public class WebClientConfig {

    @Value("${viacep.url}")
    private String viaCepUrl;

    // O WebClient.Builder do Spring já vem configurado com o Jackson para converter JSON em objetos Java
    @Bean
    public WebClient viaCepWebClient(WebClient.Builder builder) {
        return builder.baseUrl(viaCepUrl).build();
    }
}
