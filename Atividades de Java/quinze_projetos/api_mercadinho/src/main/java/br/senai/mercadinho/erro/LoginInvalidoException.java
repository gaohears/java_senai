package br.senai.mercadinho.erro;

// Vira resposta HTTP 401 (Unauthorized)
public class LoginInvalidoException extends RuntimeException {
    public LoginInvalidoException() {
        super("E-mail ou senha incorretos.");
    }
}
