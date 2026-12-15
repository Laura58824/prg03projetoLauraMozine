package br.com.ifba.gestaoanimal.cep.service;

import br.com.ifba.gestaoanimal.cep.dto.EnderecoResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.infrastructure.exception.ServicoExternoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Testa o consumo do ViaCEP sem acessar a internet:
// o WebClient recebe uma "exchangeFunction" falsa que devolve a resposta que queremos simular.
class CepServiceTest {

    private CepService servicoQueResponde(HttpStatus status, String json) {
        WebClient webClient = WebClient.builder()
                .baseUrl("http://viacep.teste")
                .exchangeFunction(request -> Mono.just(ClientResponse.create(status)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body(json)
                        .build()))
                .build();
        return new CepService(webClient);
    }

    @Test
    void consultaBemSucedidaConverteOJson() {
        CepService service = servicoQueResponde(HttpStatus.OK, """
                {"cep": "44900-000", "logradouro": "Rua A", "complemento": "",
                 "bairro": "Centro", "localidade": "Irece", "uf": "BA", "ibge": "2914604"}
                """);

        EnderecoResponseDTO endereco = service.buscarEndereco("44900-000");

        assertEquals("44900-000", endereco.getCep());
        assertEquals("Irece", endereco.getCidade());
        assertEquals("BA", endereco.getUf());
    }

    @Test
    void cepInexistenteLancaNaoEncontrado() {
        CepService service = servicoQueResponde(HttpStatus.OK, "{\"erro\": \"true\"}");
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarEndereco("99999999"));
    }

    @Test
    void cepInexistenteComErroBooleanoLancaNaoEncontrado() {
        CepService service = servicoQueResponde(HttpStatus.OK, "{\"erro\": true}");
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarEndereco("99999999"));
    }

    @Test
    void respostaDeErroDaApiLancaServicoExterno() {
        CepService service = servicoQueResponde(HttpStatus.INTERNAL_SERVER_ERROR, "{}");
        assertThrows(ServicoExternoException.class, () -> service.buscarEndereco("44900000"));
    }

    @Test
    void falhaDeComunicacaoLancaServicoExterno() {
        WebClient webClientSemConexao = WebClient.builder()
                .baseUrl("http://viacep.teste")
                .exchangeFunction(request -> Mono.error(new RuntimeException("Connection refused")))
                .build();
        CepService service = new CepService(webClientSemConexao);

        assertThrows(ServicoExternoException.class, () -> service.buscarEndereco("44900000"));
    }

    @Test
    void cepComFormatoInvalidoLancaIllegalArgument() {
        CepService service = servicoQueResponde(HttpStatus.OK, "{}");
        assertThrows(IllegalArgumentException.class, () -> service.buscarEndereco("123"));
    }
}
