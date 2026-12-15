package controle_financeiro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Salva e carrega os dados num arquivo de texto.
// Cada linha do arquivo é um gasto ou uma entrada, com os campos separados por ";":
//   FIXO;Internet;100.0;CASA;PIX;true;15
//   PARCELADO;Notebook;300.0;NECESSIDADE;PIX;false;3
//   NO MÊS;Mercado;350.0;NECESSIDADE;DÉBITO;true;05/12
//   ENTRADA;Quartel;05/12;5000.0
public class ArquivoFinancas {

    // O arquivo fica na pasta de onde o programa é rodado (no VS Code: a pasta aberta)
    static final Path CAMINHO = Path.of("financas.txt");

    // "static": dá para chamar sem criar objeto -> ArquivoFinancas.salvar(financas)
    public static void salvar(Financas financas) throws IOException {
        ArrayList<String> linhas = new ArrayList<>();

        for (Gasto g : financas.gastos) {
            linhas.add(g.getModo() + ";" + limpar(g.nome) + ";" + g.valor + ";" + g.categoria + ";"
                    + g.tipoPagamento + ";" + g.pago + ";" + limpar(g.getExtra()));
        }

        for (Entrada e : financas.entradas) {
            linhas.add("ENTRADA;" + limpar(e.nome) + ";" + limpar(e.data) + ";" + e.valor);
        }

        // Escreve todas as linhas de uma vez (apaga o conteúdo antigo do arquivo)
        Files.write(CAMINHO, linhas, StandardCharsets.UTF_8);
    }

    public static void carregar(Financas financas) throws IOException {
        // Primeira vez que o programa roda: o arquivo ainda não existe, então não há nada para ler
        if (!Files.exists(CAMINHO)) {
            return;
        }

        List<String> linhas = Files.readAllLines(CAMINHO, StandardCharsets.UTF_8);
        for (String linha : linhas) {
            if (linha.isBlank()) {
                continue; // pula linhas vazias
            }
            try {
                lerLinha(financas, linha.split(";", -1));
            } catch (RuntimeException erro) {
                // Uma linha estragada (editada à mão, por exemplo) não impede de ler as outras
                System.out.println("Linha ignorada no financas.txt: " + linha);
            }
        }
    }

    // Transforma os pedaços de uma linha no objeto certo e guarda no Financas
    private static void lerLinha(Financas financas, String[] partes) {
        String tipo = partes[0];

        if (tipo.equals("ENTRADA")) {
            financas.adicionarEntrada(new Entrada(partes[1], partes[2], Double.parseDouble(partes[3])));
            return;
        }

        String nome = partes[1];
        double valor = Double.parseDouble(partes[2]);
        String categoria = partes[3];
        String pagamento = partes[4];
        boolean pago = Boolean.parseBoolean(partes[5]);
        String extra = partes[6];

        if (tipo.equals("FIXO")) {
            financas.adicionarGasto(new GastoFixo(nome, valor, categoria, pagamento, pago, Integer.parseInt(extra)));
        }
        else if (tipo.equals("PARCELADO")) {
            financas.adicionarGasto(new Parcelamento(nome, valor, categoria, pagamento, pago, Integer.parseInt(extra)));
        }
        else if (tipo.equals("NO MÊS")) {
            financas.adicionarGasto(new GastoDoMes(nome, valor, categoria, pagamento, pago, extra));
        }
        else {
            throw new IllegalArgumentException("Tipo desconhecido: " + tipo);
        }
    }

    // O ";" separa os campos, então ele não pode aparecer dentro de um nome
    private static String limpar(String texto) {
        return texto.replace(";", ",");
    }
}
