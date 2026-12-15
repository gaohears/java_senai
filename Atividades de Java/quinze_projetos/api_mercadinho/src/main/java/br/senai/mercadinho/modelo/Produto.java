package br.senai.mercadinho.modelo;

import br.senai.mercadinho.erro.RegraDeNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    // BigDecimal: o tipo certo para dinheiro (double tem erros de arredondamento)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "estoque_minimo", nullable = false)
    private int estoqueMinimo;

    // RELACIONAMENTO: muitos produtos para uma categoria (chave estrangeira categoria_id)
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    protected Produto() { }

    public Produto(String nome, BigDecimal preco, int quantidade, int estoqueMinimo, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
        this.categoria = categoria;
    }

    // As regras de estoque ficam DENTRO da entidade (encapsulamento):
    // ninguém faz setQuantidade(-5), só darEntrada/darSaida.
    public void darEntrada(int unidades) {
        quantidade += unidades;
    }

    public void darSaida(int unidades) {
        if (unidades > quantidade) {
            throw new RegraDeNegocioException("Estoque insuficiente de \"" + nome
                    + "\". Disponível: " + quantidade + ", pedido: " + unidades + ".");
        }
        quantidade -= unidades;
    }

    public boolean estaAbaixoDoMinimo() {
        return quantidade < estoqueMinimo;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public Categoria getCategoria() { return categoria; }

    public void setNome(String nome) { this.nome = nome; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
