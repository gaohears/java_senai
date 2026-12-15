package estoque;

// MODELO: representa uma linha da tabela "categorias".
public class Categoria {
    private int id;
    private String nome;

    public Categoria(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    // Construtor para categoria nova (o id quem gera é o banco: AUTO_INCREMENT)
    public Categoria(String nome) {
        this(0, nome);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    @Override
    public String toString() {
        return "[" + id + "] " + nome;
    }
}
