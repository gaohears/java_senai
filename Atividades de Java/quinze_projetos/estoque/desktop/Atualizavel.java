package estoque.desktop;

// INTERFACE: um "contrato". Toda aba que implementa Atualizavel
// é obrigada a ter o método atualizar().
// A TelaPrincipal chama atualizar() sempre que o usuário troca de aba,
// sem precisar saber se é a aba de produtos, vendas ou relatórios (polimorfismo).
public interface Atualizavel {
    void atualizar();
}
