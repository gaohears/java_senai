package br.senai.mercadinho.erro;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

// @RestControllerAdvice: "pega" as exceções lançadas em QUALQUER controller
// e transforma numa resposta JSON com o código HTTP certo.
// Assim os controllers não precisam de try-catch.
@RestControllerAdvice
public class TratadorDeErros {
    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> naoEncontrado(RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, "Não encontrado", e.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<RespostaErro> regraDeNegocio(RegraDeNegocioException e) {
        return resposta(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio", e.getMessage());
    }

    @ExceptionHandler(LoginInvalidoException.class)
    public ResponseEntity<RespostaErro> loginInvalido(LoginInvalidoException e) {
        return resposta(HttpStatus.UNAUTHORIZED, "Login inválido", e.getMessage());
    }

    // Erros do @Valid: lista cada campo com problema
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> validacao(MethodArgumentNotValidException e) {
        List<String> detalhes = e.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest().body(RespostaErro.de(400, "Dados inválidos",
                "Corrija os campos e tente de novo.", detalhes));
    }

    // JSON mal escrito ou tipo errado (ex.: "preco": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErro> jsonInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST, "JSON inválido", "O corpo da requisição não está num formato válido.");
    }

    // Ex.: GET /api/produtos/abc (id deveria ser número)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespostaErro> tipoErrado(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O valor \"" + e.getValue() + "\" não é válido para \"" + e.getName() + "\".");
    }

    // Ex.: e-mail ou categoria repetidos (UNIQUE no banco)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespostaErro> integridade(DataIntegrityViolationException e) {
        return resposta(HttpStatus.CONFLICT, "Conflito", "Já existe um registro com esses dados.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RespostaErro> rotaInexistente(NoResourceFoundException e) {
        return resposta(HttpStatus.NOT_FOUND, "Não encontrado", "Essa rota não existe.");
    }

    // As de segurança são relançadas para o Spring Security responder 401/403
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void seguranca(RuntimeException e) {
        throw e;
    }

    // Qualquer outro erro: 500, sem mostrar detalhes internos para o cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaErro> inesperado(Exception e) {
        log.error("Erro inesperado", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado.");
    }

    private ResponseEntity<RespostaErro> resposta(HttpStatus status, String erro, String mensagem) {
        return ResponseEntity.status(status).body(RespostaErro.de(status.value(), erro, mensagem));
    }
}
