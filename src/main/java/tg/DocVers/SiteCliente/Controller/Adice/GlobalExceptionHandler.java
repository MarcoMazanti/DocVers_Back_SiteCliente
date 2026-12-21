package tg.DocVers.SiteCliente.Controller.Adice;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tg.DocVers.SiteCliente.DTO.External.ErrorResponse;
import tg.DocVers.SiteCliente.Exception.*;

import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    private ResponseEntity<Object> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), mensagem, LocalDateTime.now()));
    }

    // Erro 400 - Bad Request
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<Object> handleRequisicaoIncompletaException(DadosInvalidosException ex) {
        return resposta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .orElse("Dados inválidos.");
        return resposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Object> handleCorpoInvalido(Exception ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida.");
    }

    // Erro 401 - Unauthorized
    @ExceptionHandler(SolicitacaoNegadaException.class)
    public ResponseEntity<Object> handleSolicitacaoNegadaException(SolicitacaoNegadaException ex) {
        return resposta(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    // Erro 403 - Forbidden
    @ExceptionHandler(AcessoProibidoException.class)
    public ResponseEntity<Object> handleAcessoProibido(AcessoProibidoException ex) {
        return resposta(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // Erro 404 - Not Found
    @ExceptionHandler(RegistroInexistenteException.class)
    public ResponseEntity<Object> handleRegistroInexistenteException(RegistroInexistenteException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Erro 409 - Conflict
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<Object> handleConflito(ConflitoException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleIntegridade(DataIntegrityViolationException ex) {
        logger.log(Level.WARNING, "Violação de integridade", ex);
        return resposta(HttpStatus.CONFLICT, "Já existe um registro com estes dados.");
    }

    // Erro 500 - Internal Server Error
    @ExceptionHandler(FileException.class)
    public ResponseEntity<Object> handleFileException(FileException ex) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneric(Exception ex) {
        // 404 (rota inexistente), 405, 415... lançados pelo próprio Spring MVC mantêm o status correto
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatus status = HttpStatus.valueOf(springError.getStatusCode().value());
            return resposta(status, status.getReasonPhrase());
        }

        // Detalhe só no log: não expor mensagens internas ao cliente
        logger.log(Level.SEVERE, "Erro não tratado", ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor.");
    }

    // Erro 501 - Not Implemented
    @ExceptionHandler(DevelopingException.class)
    public ResponseEntity<Object> handleDevelopingException(DevelopingException ex) {
        return resposta(HttpStatus.NOT_IMPLEMENTED, ex.getMessage());
    }

    // Erro 502 - API de Documentações fora do ar ou lenta demais
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Object> handleDocsIndisponivel(ResourceAccessException ex) {
        logger.log(Level.WARNING, "API de Documentações indisponível", ex);
        return resposta(HttpStatus.BAD_GATEWAY, "Serviço de documentações indisponível no momento.");
    }
}