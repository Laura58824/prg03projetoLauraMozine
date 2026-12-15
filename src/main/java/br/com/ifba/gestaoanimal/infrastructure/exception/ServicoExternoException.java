package br.com.ifba.gestaoanimal.infrastructure.exception;

// Falha ao consultar uma API externa (ex: ViaCEP fora do ar ou respondendo com erro) -> 503 na API
public class ServicoExternoException extends RuntimeException {

    public ServicoExternoException(String mensagem) {
        super(mensagem);
    }

}
