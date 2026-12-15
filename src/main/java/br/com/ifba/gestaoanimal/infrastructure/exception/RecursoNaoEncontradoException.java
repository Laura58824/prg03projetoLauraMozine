package br.com.ifba.gestaoanimal.infrastructure.exception;

// Exceção própria para quando o registro buscado não existe no banco (vira 404 na API)
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

}
