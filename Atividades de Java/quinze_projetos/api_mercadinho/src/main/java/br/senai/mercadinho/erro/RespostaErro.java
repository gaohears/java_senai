package br.senai.mercadinho.erro;

import java.time.LocalDateTime;
import java.util.List;

// RECORD: classe só de dados, o Java cria construtor, getters, equals e toString sozinho.
// Todo erro da API sai neste formato JSON, sempre igual:
// { "status": 404, "erro": "Não encontrado", "mensagem": "...", "detalhes": [], "momento": "..." }
public record RespostaErro(
        int status,
        String erro,
        String mensagem,
        List<String> detalhes,
        LocalDateTime momento) {

    public static RespostaErro de(int status, String erro, String mensagem) {
        return new RespostaErro(status, erro, mensagem, List.of(), LocalDateTime.now());
    }

    public static RespostaErro de(int status, String erro, String mensagem, List<String> detalhes) {
        return new RespostaErro(status, erro, mensagem, detalhes, LocalDateTime.now());
    }
}
