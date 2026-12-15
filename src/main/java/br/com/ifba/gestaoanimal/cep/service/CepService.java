package br.com.ifba.gestaoanimal.cep.service;

import br.com.ifba.gestaoanimal.cep.dto.EnderecoResponseDTO;
import br.com.ifba.gestaoanimal.cep.dto.ViaCepResponse;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.infrastructure.exception.ServicoExternoException;
import java.time.Duration;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

// Consome a API do ViaCEP com o WebClient.
//
// Estratégia: o resto do projeto é Spring MVC (síncrono). Por isso a chamada é montada de forma reativa
// (retrieve, onStatus, timeout, onErrorMap) e o block() é usado UMA única vez, no final, com tempo limite de 5s.
// Assim o controller continua simples e a requisição nunca fica travada esperando o ViaCEP para sempre.
@Service
public class CepService {

    private static final Duration TEMPO_LIMITE = Duration.ofSeconds(5);

    private final WebClient viaCepWebClient;

    // Injeção pelo construtor (facilita o teste: dá para passar um WebClient falso)
    public CepService(WebClient viaCepWebClient) {
        this.viaCepWebClient = viaCepWebClient;
    }

    public EnderecoResponseDTO buscarEndereco(String cep) {
        // aceita "44900-000" ou "44900000"
        String cepNumeros = cep == null ? "" : cep.replaceAll("\\D", "");
        if (cepNumeros.length() != 8) {
            throw new IllegalArgumentException("O CEP deve ter 8 números.");
        }

        ViaCepResponse resposta = viaCepWebClient.get()
                .uri("/{cep}/json/", cepNumeros)                     // GET {baseUrl}/44900000/json/
                .retrieve()
                // ViaCEP respondeu com erro HTTP (4xx ou 5xx)
                .onStatus(HttpStatusCode::isError, r -> Mono.error(new ServicoExternoException(
                        "O serviço de CEP respondeu com erro (HTTP " + r.statusCode().value() + ").")))
                .bodyToMono(ViaCepResponse.class)                      // converte o JSON para objeto Java
                .timeout(TEMPO_LIMITE)
                // falha de comunicação (sem internet, DNS, conexão recusada, tempo esgotado...)
                .onErrorMap(e -> !(e instanceof ServicoExternoException),
                        e -> new ServicoExternoException("Não foi possível consultar o serviço de CEP no momento."))
                .block();

        if (resposta == null || (resposta.getErro() != null && "true".equals(String.valueOf(resposta.getErro())))) {
            throw new RecursoNaoEncontradoException("CEP não encontrado: " + cepNumeros);
        }
        return EnderecoResponseDTO.fromViaCep(resposta);
    }
}
