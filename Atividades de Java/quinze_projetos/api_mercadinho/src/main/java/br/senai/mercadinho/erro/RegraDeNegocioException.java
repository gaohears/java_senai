package br.senai.mercadinho.erro;

// Vira resposta HTTP 422 (Unprocessable Content): os dados estão no formato certo,
// mas ferem uma regra do negócio (ex.: vender mais do que tem em estoque).
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
