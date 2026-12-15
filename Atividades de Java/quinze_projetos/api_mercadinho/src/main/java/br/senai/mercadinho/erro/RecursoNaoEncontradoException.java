package br.senai.mercadinho.erro;

// Vira resposta HTTP 404 (Not Found) no TratadorDeErros
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
