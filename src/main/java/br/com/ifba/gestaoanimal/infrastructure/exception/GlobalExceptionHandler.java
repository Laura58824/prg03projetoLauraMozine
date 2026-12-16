package br.com.ifba.gestaoanimal.infrastructure.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// Captura as exceções lançadas nos controllers REST e converte no status HTTP correto.
// Todas as respostas de erro têm o mesmo formato: timestamp, status, erro e mensagem (ou mensagens).
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- 400 Bad Request ----------

    // Falha nas validações do DTO (@NotNull, @Size, @Email...): devolve o erro de cada campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> erroValidacao(MethodArgumentNotValidException e) {
        Map<String, String> mensagens = new LinkedHashMap<>();
        for (FieldError campo : e.getBindingResult().getFieldErrors()) {
            // se o mesmo campo tiver mais de um erro, fica a primeira mensagem
            mensagens.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", LocalDateTime.now().toString());
        corpo.put("status", HttpStatus.BAD_REQUEST.value());
        corpo.put("erro", "Erro de validação");
        corpo.put("mensagens", mensagens);
        return ResponseEntity.badRequest().body(corpo);
    }

    // Dados inválidos detectados no service
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> requisicaoInvalida(IllegalArgumentException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // JSON mal formado, enum com valor que não existe ou data em formato errado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique o formato do JSON, das datas (aaaa-mm-dd) e dos valores dos campos.");
    }

    // Parâmetro da URL com tipo errado (ex: /api/animais/abc ou /status/INEXISTENTE)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + e.getName() + "'.");
    }

    // Parâmetro obrigatório ausente (ex: /buscar sem ?nome=)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> parametroAusente(MissingServletRequestParameterException e) {
        return resposta(HttpStatus.BAD_REQUEST, "O parâmetro '" + e.getParameterName() + "' é obrigatório.");
    }

    // Ordenação por um campo que não existe na entidade (?sort=campoInexistente)
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Map<String, Object>> campoOrdenacaoInvalido(PropertyReferenceException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Campo de ordenação inválido: " + e.getPropertyName());
    }

    // ---------- 401 / 403 ----------

    // Login ou senha errados no /api/auth/login
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> naoAutenticado(AuthenticationException e) {
        return resposta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    // Usuário logado, mas o perfil não tem a permissão exigida (@PreAuthorize) ou a regra não permite
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> acessoNegado(AccessDeniedException e) {
        return resposta(HttpStatus.FORBIDDEN, "Você não tem permissão para realizar esta operação.");
    }

    // ---------- 404 / 405 ----------

    // Registro não encontrado no banco
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // URL que não existe na API
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> rotaNaoEncontrada(NoResourceFoundException e) {
        return resposta(HttpStatus.NOT_FOUND, "Endereço não encontrado na API.");
    }

    // Verbo HTTP não suportado na rota (ex: DELETE em /api/logs-auditoria)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> metodoNaoSuportado(HttpRequestMethodNotSupportedException e) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método " + e.getMethod() + " não é suportado nesta rota.");
    }

    // ---------- 409 Conflict ----------

    // Regra de negócio violada (CPF repetido, registro já inativo, animal já adotado...)
    // Foto maior que o limite do application.properties
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> arquivoGrande(MaxUploadSizeExceededException e) {
        return resposta(HttpStatus.BAD_REQUEST, "A foto deve ter no máximo 2 MB.");
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> conflito(IllegalStateException e) {
        return resposta(HttpStatus.CONFLICT, e.getMessage());
    }

    // Restrição do banco violada (valor duplicado, registro em uso por outro cadastro...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridade(DataIntegrityViolationException e) {
        // O usuário vê uma mensagem simples; o motivo exato do banco (qual regra falhou) fica no console
        log.warn("Restrição do banco recusou a operação: {}", e.getMostSpecificCause().getMessage());
        return resposta(HttpStatus.CONFLICT,
                "A operação viola uma restrição do banco de dados (registro duplicado ou em uso por outro cadastro).");
    }

    // ---------- 503 ----------

    // API externa (ViaCEP) fora do ar ou respondendo com erro
    @ExceptionHandler(ServicoExternoException.class)
    public ResponseEntity<Map<String, Object>> servicoExterno(ServicoExternoException e) {
        return resposta(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    // ---------- 500 ----------

    // Qualquer outro erro: registra no log do servidor, mas não mostra detalhes internos para o cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> erroInesperado(Exception e) {
        log.error("Erro inesperado na API", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado no servidor.");
    }

    private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(corpoErro(status, mensagem));
    }

    // Monta o corpo de erro padrão. É público porque o SecurityConfig usa o mesmo formato
    // para os erros 401 e 403 que acontecem antes de chegar nos controllers.
    public static Map<String, Object> corpoErro(HttpStatus status, String mensagem) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", LocalDateTime.now().toString());
        corpo.put("status", status.value());
        corpo.put("erro", titulo(status));
        corpo.put("mensagem", mensagem);
        return corpo;
    }

    private static String titulo(HttpStatus status) {
        switch (status) {
            case BAD_REQUEST: return "Requisição inválida";
            case UNAUTHORIZED: return "Não autenticado";
            case FORBIDDEN: return "Acesso negado";
            case NOT_FOUND: return "Não encontrado";
            case METHOD_NOT_ALLOWED: return "Método não permitido";
            case CONFLICT: return "Conflito";
            case SERVICE_UNAVAILABLE: return "Serviço indisponível";
            default: return "Erro interno do servidor";
        }
    }

}
